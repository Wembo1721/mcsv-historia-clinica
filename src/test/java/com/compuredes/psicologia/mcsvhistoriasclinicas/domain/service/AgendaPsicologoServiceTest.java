package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.CitaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.DisponibilidadPsicologoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AgendaPsicologoServiceTest {
    private final DisponibilidadPsicologoRepositoryPort disponibilidadRepository =
            mock(DisponibilidadPsicologoRepositoryPort.class);
    private final CitaRepositoryPort citaRepository = mock(CitaRepositoryPort.class);
    private final AgendaPsicologoService service =
            new AgendaPsicologoService(disponibilidadRepository, citaRepository);
    private final LocalDate monday = LocalDate.of(2026, 11, 2);

    @BeforeEach
    void setUp() {
        when(disponibilidadRepository.buscarPorPsicologoYDia(7, 1))
                .thenReturn(List.of(disponibilidad(LocalTime.of(9, 0), LocalTime.of(10, 0))));
        when(citaRepository.buscarPorPsicologoYFechaEntre(7, monday.atStartOfDay(), monday.atTime(LocalTime.MAX)))
                .thenReturn(List.of());
    }

    @Test
    void canceledAppointmentsDoNotBlockSlots() {
        Cita canceled = cita(LocalDateTime.of(2026, 11, 2, 9, 0), "CANCELADA");
        when(citaRepository.buscarPorPsicologoYFechaEntre(7, monday.atStartOfDay(), monday.atTime(LocalTime.MAX)))
                .thenReturn(List.of(canceled));

        List<AgendaPsicologoService.SlotDisponible> slots =
                service.calcularSlotsDisponibles(7, monday, 30);

        assertEquals(2, slots.size());
    }

    @Test
    void activeAppointmentsBlockTheirSlot() {
        Cita confirmed = cita(LocalDateTime.of(2026, 11, 2, 9, 0), "CONFIRMADA");
        when(citaRepository.buscarPorPsicologoYFechaEntre(7, monday.atStartOfDay(), monday.atTime(LocalTime.MAX)))
                .thenReturn(List.of(confirmed));

        List<AgendaPsicologoService.SlotDisponible> slots =
                service.calcularSlotsDisponibles(7, monday, 30);

        assertEquals(1, slots.size());
        assertEquals(LocalDateTime.of(2026, 11, 2, 9, 30), slots.getFirst().getInicio());
    }

    private DisponibilidadPsicologo disponibilidad(LocalTime inicio, LocalTime fin) {
        DisponibilidadPsicologo disponibilidad = new DisponibilidadPsicologo();
        disponibilidad.setDiaSemana(1);
        disponibilidad.setHoraInicio(inicio);
        disponibilidad.setHoraFin(fin);
        return disponibilidad;
    }

    private Cita cita(LocalDateTime fecha, String estado) {
        Cita cita = new Cita();
        cita.setIdCit(1);
        cita.setPsicologoId(7);
        cita.setFechaCita(fecha);
        cita.setEstado(estado);
        return cita;
    }
}
