package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.ResourceNotFoundException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.CitaUseCase;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.CitaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.NotificacionEventPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CitaService extends BaseCrudService<Cita, Integer> implements CitaUseCase {

    private final CitaRepositoryPort citaRepository;
    private final NotificacionEventPort notificacionEventPort;
    private final PacienteRepositoryPort pacienteRepository;

    public CitaService(
            CitaRepositoryPort citaRepository,
            NotificacionEventPort notificacionEventPort,
            PacienteRepositoryPort pacienteRepository) {
        super(citaRepository);
        this.citaRepository = citaRepository;
        this.notificacionEventPort = notificacionEventPort;
        this.pacienteRepository = pacienteRepository;
    }

    @Override
    public Cita crear(Cita cita) {
        validarDisponibilidad(cita, null);

        // 🔹 Validar estado del paciente antes de crear la cita
        if (cita.getPacienteId() != null) {
            Paciente paciente = pacienteRepository.buscarPorId(cita.getPacienteId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Paciente", "id", cita.getPacienteId().toString()));

            if ("ALTA".equalsIgnoreCase(paciente.getEstado())) {
                // Puedes definir tu propia excepción de negocio si quieres mapearla a 400
                throw new IllegalStateException(
                        "No se puede crear una cita para un paciente en estado ALTA");
            }
        }

        if (cita.getFechaCreacion() == null) {
            cita.setFechaCreacion(LocalDateTime.now());
        }
        if (cita.getEstado() == null || cita.getEstado().isBlank()) {
            cita.setEstado("PENDIENTE");
        }
        Cita saved = super.crear(cita);

        publicarNotificacionCita(saved);
        return saved;
    }

    private void publicarNotificacionCita(Cita cita) {
        CitaCreadaEvent event = new CitaCreadaEvent(
                cita.getIdCit(),
                cita.getFechaCita(),
                cita.getPacienteId(),
                cita.getPsicologoId(),
                cita.getEstado()
        );
        notificacionEventPort.publicarCitaCreada(event);
    }

    @Override
    public Optional<Cita> obtenerPorId(Integer id) {
        return repository.buscarPorId(id);
    }

    @Override
    protected Cita merge(Cita actual, Cita cambios) {
        actual.setPacienteId(cambios.getPacienteId());
        actual.setPsicologoId(cambios.getPsicologoId());
        actual.setFechaCita(cambios.getFechaCita());
        actual.setFechaCreacion(cambios.getFechaCreacion());
        actual.setMotivo(cambios.getMotivo());
        actual.setObservacion(cambios.getObservacion());
        actual.setCreadaPor(cambios.getCreadaPor());
        return actual;
    }

    @Override
    public Optional<Cita> actualizar(Integer id, Cita cambios) {
        return citaRepository.buscarPorId(id).map(actual -> {
            LocalDateTime fechaAnterior = actual.getFechaCita();
            Integer psicologoAnterior = actual.getPsicologoId();
            Cita actualizada = merge(actual, cambios);
            boolean agendaCambio = !Objects.equals(fechaAnterior, actualizada.getFechaCita())
                    || !Objects.equals(psicologoAnterior, actualizada.getPsicologoId());
            if (agendaCambio) {
                actualizada.setEstado("REAGENDADA");
            }
            validarDisponibilidad(actualizada, id);
            Cita guardada = citaRepository.guardar(actualizada);
            if (agendaCambio) {
                publicarNotificacionCita(guardada);
            }
            return guardada;
        });
    }

    @Override
    public List<Cita> listar() {
        return repository.listar();
    }

    @Override
    public boolean eliminar(Integer id) {
        if (!repository.existePorId(id)) {
            return false;
        }
        repository.eliminarPorId(id);
        return true;
    }

    @Override
    public List<Cita> listarPorPsicologoYFechaEntre(Integer psicologoId, LocalDateTime desde, LocalDateTime hasta) {
        return citaRepository.buscarPorPsicologoYFechaEntre(psicologoId, desde, hasta);
    }

    @Override
    public List<Cita> listarPorPaciente(Integer pacienteId) {
        return citaRepository.buscarPorPaciente(pacienteId);
    }

    @Override
    public Cita confirmar(Integer id) {
        Cita cita = citaRepository.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita", "id", id.toString()));
        if ("CONFIRMADA".equalsIgnoreCase(cita.getEstado())) {
            return cita;
        }
        cita.setEstado("CONFIRMADA");
        Cita guardada = citaRepository.guardar(cita);
        publicarNotificacionCita(guardada);
        return guardada;
    }

    @Override
    public Cita cancelar(Integer id) {
        Cita cita = citaRepository.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita", "id", id.toString()));
        if ("CANCELADA".equalsIgnoreCase(cita.getEstado())) {
            return cita;
        }
        cita.setEstado("CANCELADA");
        Cita guardada = citaRepository.guardar(cita);
        publicarNotificacionCita(guardada);
        return guardada;
    }

    @Override
    public Cita reagendar(Integer id, Cita cambios) {
        Cita cita = citaRepository.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita", "id", id.toString()));

        LocalDateTime fechaAnterior = cita.getFechaCita();
        Integer psicologoAnterior = cita.getPsicologoId();
        Integer psicologoNuevo = cambios.getPsicologoId() != null
                ? cambios.getPsicologoId()
                : psicologoAnterior;
        Cita propuesta = new Cita();
        propuesta.setIdCit(id);
        propuesta.setPsicologoId(psicologoNuevo);
        propuesta.setFechaCita(cambios.getFechaCita());
        validarDisponibilidad(propuesta, id);

        cita.setFechaCita(cambios.getFechaCita());
        cita.setPsicologoId(psicologoNuevo);
        cita.setMotivo(cambios.getMotivo());
        cita.setObservacion(cambios.getObservacion());
        boolean agendaCambio = !Objects.equals(fechaAnterior, cita.getFechaCita())
                || !Objects.equals(psicologoAnterior, cita.getPsicologoId());
        if (agendaCambio) {
            cita.setEstado("REAGENDADA");
        }

        Cita guardada = citaRepository.guardar(cita);
        if (agendaCambio) {
            publicarNotificacionCita(guardada);
        }
        return guardada;
    }

    private void validarDisponibilidad(Cita cita, Integer citaExcluidaId) {
        if (cita.getPsicologoId() == null || cita.getFechaCita() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El psicólogo y la fecha de la cita son obligatorios."
            );
        }

        if ("CANCELADA".equalsIgnoreCase(cita.getEstado())) return;

        LocalDateTime fechaCita = cita.getFechaCita();
        LocalDateTime desde = fechaCita.toLocalDate().atStartOfDay();
        LocalDateTime hasta = desde.plusDays(1);
        boolean horarioOcupado = citaRepository
                .buscarPorPsicologoYFechaEntre(cita.getPsicologoId(), desde, hasta)
                .stream()
                .filter(reservada -> citaExcluidaId == null || !citaExcluidaId.equals(reservada.getIdCit()))
                .filter(reservada -> !"CANCELADA".equalsIgnoreCase(reservada.getEstado()))
                .map(Cita::getFechaCita)
                .filter(Objects::nonNull)
                .map(reservada -> reservada.truncatedTo(ChronoUnit.MINUTES))
                .anyMatch(reservada -> reservada.equals(fechaCita.truncatedTo(ChronoUnit.MINUTES)));

        if (horarioOcupado) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Este psicólogo ya tiene una cita reservada para esa fecha y hora."
            );
        }
    }

}