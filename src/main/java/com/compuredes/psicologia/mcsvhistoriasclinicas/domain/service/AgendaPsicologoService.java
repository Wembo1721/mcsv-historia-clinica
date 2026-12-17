package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.CitaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.DisponibilidadPsicologoRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class AgendaPsicologoService {

    private final DisponibilidadPsicologoRepositoryPort disponibilidadRepository;
    private final CitaRepositoryPort citaRepository;

    public AgendaPsicologoService(DisponibilidadPsicologoRepositoryPort disponibilidadRepository,
                                  CitaRepositoryPort citaRepository) {
        this.disponibilidadRepository = disponibilidadRepository;
        this.citaRepository = citaRepository;
    }

    public static class SlotDisponible {
        private LocalDateTime inicio;
        private LocalDateTime fin;

        public SlotDisponible(LocalDateTime inicio, LocalDateTime fin) {
            this.inicio = inicio;
            this.fin = fin;
        }

        public LocalDateTime getInicio() { return inicio; }
        public LocalDateTime getFin() { return fin; }
    }

    public List<SlotDisponible> calcularSlotsDisponibles(
            Integer psicologoId,
            LocalDate fecha,
            int duracionMinutos
    ) {
        return calcularSlotsDisponibles(
                fecha,
                disponibilidadRepository.buscarPorPsicologoYDia(psicologoId, fecha.getDayOfWeek().getValue()),
                citasEnFecha(psicologoId, fecha),
                duracionMinutos
        );
    }

    private List<Cita> citasEnFecha(Integer psicologoId, LocalDate fecha) {
        return citaRepository.buscarPorPsicologoYFechaEntre(
                psicologoId,
                fecha.atStartOfDay(),
                fecha.atTime(LocalTime.MAX)
        );
    }

    private List<SlotDisponible> calcularSlotsDisponibles(
            LocalDate fecha,
            List<DisponibilidadPsicologo> disponibilidades,
            List<Cita> citas,
            int duracionMinutos
    ) {
        if (duracionMinutos <= 0) {
            throw new IllegalArgumentException("La duración del slot debe ser mayor que cero.");
        }

        List<LocalDateTime> instantesCitas = citas.stream()
                .filter(cita -> cita.getFechaCita() != null)
                .filter(cita -> !esCancelada(cita))
                .map(Cita::getFechaCita)
                .toList();
        Map<LocalDateTime, SlotDisponible> slotsUnicos = new TreeMap<>();

        for (DisponibilidadPsicologo disponibilidad : disponibilidades) {
            LocalDateTime bloqueInicio = fecha.atTime(disponibilidad.getHoraInicio());
            LocalDateTime bloqueFin = fecha.atTime(disponibilidad.getHoraFin());
            LocalDateTime slotInicio = bloqueInicio;

            while (!slotInicio.plusMinutes(duracionMinutos).isAfter(bloqueFin)) {
                LocalDateTime slotFin = slotInicio.plusMinutes(duracionMinutos);
                if (!estaOcupado(slotInicio, slotFin, instantesCitas)) {
                    slotsUnicos.putIfAbsent(slotInicio, new SlotDisponible(slotInicio, slotFin));
                }
                slotInicio = slotFin;
            }
        }

        return slotsUnicos.values().stream()
                .sorted(Comparator.comparing(SlotDisponible::getInicio))
                .toList();
    }

    private boolean esCancelada(Cita cita) {
        return "CANCELADA".equalsIgnoreCase(cita.getEstado());
    }

    private boolean estaOcupado(LocalDateTime slotInicio,
                                LocalDateTime slotFin,
                                List<LocalDateTime> instantesCitas) {

        // Regla simple: una cita se considera ocupando el slot si su fechaCita cae dentro [inicio, fin)
        for (LocalDateTime citaFecha : instantesCitas) {
            if (!citaFecha.isBefore(slotInicio) && citaFecha.isBefore(slotFin)) {
                return true;
            }
        }
        return false;
    }
}