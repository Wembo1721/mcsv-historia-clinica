package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.CitaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.NotificacionEventPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CitaServiceAvailabilityTest {
    private final CitaRepositoryPort citaRepository = mock(CitaRepositoryPort.class);
    private final NotificacionEventPort notificacionEventPort = mock(NotificacionEventPort.class);
    private final PacienteRepositoryPort pacienteRepository = mock(PacienteRepositoryPort.class);
    private final CitaService service = new CitaService(
            citaRepository,
            notificacionEventPort,
            pacienteRepository
    );

    @Test
    void creatingAppointmentAtUnscheduledTimeIsAllowedWhenItIsNotReserved() {
        Cita cita = new Cita();
        cita.setPsicologoId(12);
        cita.setFechaCita(LocalDateTime.of(2026, 11, 12, 14, 15));
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                12,
                LocalDateTime.of(2026, 11, 12, 0, 0),
                LocalDateTime.of(2026, 11, 13, 0, 0)
        )).thenReturn(List.of());
        when(citaRepository.guardar(cita)).thenReturn(cita);

        service.crear(cita);

        verify(citaRepository).guardar(cita);
        verify(notificacionEventPort).publicarCitaCreada(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void creatingAppointmentForAnAlreadyReservedMinuteReturnsBadRequest() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 12, 14, 0);
        Cita cita = new Cita();
        cita.setPsicologoId(12);
        cita.setFechaCita(start.plusSeconds(45));
        Cita existing = new Cita();
        existing.setIdCit(44);
        existing.setPsicologoId(12);
        existing.setFechaCita(start);
        existing.setEstado("CONFIRMADA");
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                12,
                LocalDateTime.of(2026, 11, 12, 0, 0),
                LocalDateTime.of(2026, 11, 13, 0, 0)
        )).thenReturn(List.of(existing));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.crear(cita));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(citaRepository, never()).guardar(cita);
    }

    @Test
    void canceledAppointmentDoesNotBlockTheSameMinute() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 12, 14, 0);
        Cita cita = new Cita();
        cita.setPsicologoId(12);
        cita.setFechaCita(start);
        Cita canceled = new Cita();
        canceled.setIdCit(44);
        canceled.setPsicologoId(12);
        canceled.setFechaCita(start);
        canceled.setEstado("CANCELADA");
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                12,
                LocalDateTime.of(2026, 11, 12, 0, 0),
                LocalDateTime.of(2026, 11, 13, 0, 0)
        )).thenReturn(List.of(canceled));
        when(citaRepository.guardar(cita)).thenReturn(cita);

        service.crear(cita);

        verify(citaRepository).guardar(cita);
    }

    @Test
    void updatingAppointmentDoesNotConflictWithItsOwnReservation() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 12, 14, 0);
        Cita existing = new Cita();
        existing.setIdCit(44);
        existing.setPacienteId(3);
        existing.setPsicologoId(12);
        existing.setFechaCita(start);
        existing.setEstado("CONFIRMADA");
        Cita changes = new Cita();
        changes.setPacienteId(3);
        changes.setPsicologoId(12);
        changes.setFechaCita(start);
        changes.setEstado("PENDIENTE");
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                12,
                LocalDateTime.of(2026, 11, 12, 0, 0),
                LocalDateTime.of(2026, 11, 13, 0, 0)
        )).thenReturn(List.of(existing));
        when(citaRepository.guardar(existing)).thenReturn(existing);

        Optional<Cita> updated = service.actualizar(44, changes);

        assertTrue(updated.isPresent());
        assertEquals("CONFIRMADA", updated.get().getEstado());
        verify(citaRepository).guardar(existing);
        verify(notificacionEventPort, never()).publicarCitaCreada(any(CitaCreadaEvent.class));
    }

    @Test
    void updatingAppointmentSchedulePublishesEventWithNewDateAndTime() {
        LocalDateTime oldDate = LocalDateTime.of(2026, 11, 12, 14, 0);
        LocalDateTime newDate = oldDate.plusDays(2).plusHours(1);
        Cita existing = new Cita();
        existing.setIdCit(44);
        existing.setPacienteId(3);
        existing.setPsicologoId(12);
        existing.setFechaCita(oldDate);
        existing.setEstado("CONFIRMADA");
        Cita changes = new Cita();
        changes.setPacienteId(3);
        changes.setPsicologoId(12);
        changes.setFechaCita(newDate);
        changes.setEstado("CONFIRMADA");
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                12,
                newDate.toLocalDate().atStartOfDay(),
                newDate.toLocalDate().plusDays(1).atStartOfDay()
        )).thenReturn(List.of());
        when(citaRepository.guardar(existing)).thenReturn(existing);

        service.actualizar(44, changes);

        ArgumentCaptor<CitaCreadaEvent> eventCaptor = ArgumentCaptor.forClass(CitaCreadaEvent.class);
        verify(notificacionEventPort).publicarCitaCreada(eventCaptor.capture());
        assertEquals(newDate, eventCaptor.getValue().getFechaCita());
        assertEquals(3, eventCaptor.getValue().getPacienteId());
        assertEquals(12, eventCaptor.getValue().getPsicologoId());
        assertEquals("REAGENDADA", eventCaptor.getValue().getEstado());
    }

    @Test
    void reschedulingAppointmentPublishesEventWithNewDateAndTime() {
        LocalDateTime oldDate = LocalDateTime.of(2026, 11, 12, 14, 0);
        LocalDateTime newDate = oldDate.plusDays(2).plusHours(1);
        Cita existing = new Cita();
        existing.setIdCit(44);
        existing.setPacienteId(3);
        existing.setPsicologoId(12);
        existing.setFechaCita(oldDate);
        existing.setEstado("CONFIRMADA");
        Cita changes = new Cita();
        changes.setFechaCita(newDate);
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                12,
                newDate.toLocalDate().atStartOfDay(),
                newDate.toLocalDate().plusDays(1).atStartOfDay()
        )).thenReturn(List.of());
        when(citaRepository.guardar(existing)).thenReturn(existing);

        service.reagendar(44, changes);

        ArgumentCaptor<CitaCreadaEvent> eventCaptor = ArgumentCaptor.forClass(CitaCreadaEvent.class);
        verify(notificacionEventPort).publicarCitaCreada(eventCaptor.capture());
        assertEquals(newDate, eventCaptor.getValue().getFechaCita());
        assertEquals("REAGENDADA", eventCaptor.getValue().getEstado());
    }

    @Test
    void confirmingAppointmentPublishesConfirmationEvent() {
        Cita existing = citaExistente("PENDIENTE");
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));
        when(citaRepository.guardar(existing)).thenReturn(existing);

        Cita confirmed = service.confirmar(44);

        assertEquals("CONFIRMADA", confirmed.getEstado());
        ArgumentCaptor<CitaCreadaEvent> eventCaptor = ArgumentCaptor.forClass(CitaCreadaEvent.class);
        verify(notificacionEventPort).publicarCitaCreada(eventCaptor.capture());
        assertEquals("CONFIRMADA", eventCaptor.getValue().getEstado());
        assertEquals(existing.getFechaCita(), eventCaptor.getValue().getFechaCita());
    }

    @Test
    void cancelingAppointmentPublishesCancellationEvent() {
        Cita existing = citaExistente("CONFIRMADA");
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));
        when(citaRepository.guardar(existing)).thenReturn(existing);

        Cita canceled = service.cancelar(44);

        assertEquals("CANCELADA", canceled.getEstado());
        ArgumentCaptor<CitaCreadaEvent> eventCaptor = ArgumentCaptor.forClass(CitaCreadaEvent.class);
        verify(notificacionEventPort).publicarCitaCreada(eventCaptor.capture());
        assertEquals("CANCELADA", eventCaptor.getValue().getEstado());
    }

    @Test
    void confirmingAlreadyConfirmedAppointmentDoesNotPublishDuplicateEvent() {
        Cita existing = citaExistente("CONFIRMADA");
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));

        service.confirmar(44);

        verify(citaRepository, never()).guardar(existing);
        verify(notificacionEventPort, never()).publicarCitaCreada(any(CitaCreadaEvent.class));
    }

    @Test
    void reschedulingWithDifferentPsychologistPublishesEvent() {
        LocalDateTime date = LocalDateTime.of(2026, 11, 12, 14, 0);
        Cita existing = citaExistente("CONFIRMADA");
        Cita changes = new Cita();
        changes.setFechaCita(date);
        changes.setPsicologoId(13);
        when(citaRepository.buscarPorId(44)).thenReturn(Optional.of(existing));
        when(citaRepository.buscarPorPsicologoYFechaEntre(
                13,
                date.toLocalDate().atStartOfDay(),
                date.toLocalDate().plusDays(1).atStartOfDay()
        )).thenReturn(List.of());
        when(citaRepository.guardar(existing)).thenReturn(existing);

        service.reagendar(44, changes);

        ArgumentCaptor<CitaCreadaEvent> eventCaptor = ArgumentCaptor.forClass(CitaCreadaEvent.class);
        verify(notificacionEventPort).publicarCitaCreada(eventCaptor.capture());
        assertEquals(13, eventCaptor.getValue().getPsicologoId());
        assertEquals("REAGENDADA", eventCaptor.getValue().getEstado());
    }

    private Cita citaExistente(String estado) {
        Cita cita = new Cita();
        cita.setIdCit(44);
        cita.setPacienteId(3);
        cita.setPsicologoId(12);
        cita.setFechaCita(LocalDateTime.of(2026, 11, 12, 14, 0));
        cita.setEstado(estado);
        return cita;
    }
}
