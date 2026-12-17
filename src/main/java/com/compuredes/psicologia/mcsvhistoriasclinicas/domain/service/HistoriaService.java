package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.ResourceNotFoundException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.ExpedienteClinico;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.HistoriaClinicaUseCase;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.HistoriaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.NotificacionEventPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HistoriaService extends BaseCrudService<HistoriaClinica,Long>
        implements HistoriaClinicaUseCase{

    private final HistoriaRepositoryPort historiaRepository;
    private final NotificacionEventPort notificacionEventPort;
    private final PacienteRepositoryPort pacienteRepository;
    private final AuditoriaEstadoPacienteService auditoriaEstadoPacienteService;

    public HistoriaService(HistoriaRepositoryPort historiaRepository,
                           NotificacionEventPort notificacionEventPort,
                           PacienteRepositoryPort pacienteRepository,
                           AuditoriaEstadoPacienteService auditoriaEstadoPacienteService) {
        super(historiaRepository);
        this.historiaRepository = historiaRepository;
        this.notificacionEventPort = notificacionEventPort;
        this.pacienteRepository = pacienteRepository;
        this.auditoriaEstadoPacienteService = auditoriaEstadoPacienteService;
    }

    @Override
    public HistoriaClinica crear(HistoriaClinica historia) {
        if (historia.getFecha() == null) {
            historia.setFecha(LocalDateTime.now());
        }

        Integer pacienteId = historia.getPacienteId();
        boolean esPrimeraHistoria = false;

        if (pacienteId != null) {
            long existentes = historiaRepository.contarPorPaciente(pacienteId);
            esPrimeraHistoria = (existentes == 0);
        }

        HistoriaClinica saved = super.crear(historia);

        // Publicar evento a Kafka
        HistoriaCreadaEvent event = new HistoriaCreadaEvent(
                saved.getIdHcl().intValue(),
                saved.getPacienteId(),
                saved.getPsicologoId(),
                saved.getCitaId(),
                saved.getDiagnostico()
        );
        notificacionEventPort.publicarHistoriaCreada(event);

        // 🔹 Si es la primera historia del paciente, marcarlo EN_TRATAMIENTO
        if (esPrimeraHistoria && pacienteId != null) {
            pacienteRepository.buscarPorId(pacienteId).ifPresent(p -> {
                String estadoAnterior = p.getEstado();
                if (!"EN_TRATAMIENTO".equalsIgnoreCase(estadoAnterior)) {
                    p.setEstado("EN_TRATAMIENTO");
                    pacienteRepository.guardar(p);
                    // aquí luego enganchamos auditoría de estado (punto 3)
                    auditoriaEstadoPacienteService.registrarCambio(
                            pacienteId, estadoAnterior,
                            p.getEstado(),
                            "HISTORIA_PRIMERA");
                }
            });
        }

        return saved;
    }


    @Override
    protected HistoriaClinica merge(HistoriaClinica actual, HistoriaClinica cambios) {
        actual.setFecha(cambios.getFecha());
        actual.setDiagnostico(cambios.getDiagnostico());
        actual.setCitaId(cambios.getCitaId());
        return actual;
    }

    @Override
    public List<HistoriaClinica> listar() {
        return super.listar();
    }

    @Override
    public ExpedienteClinico obtenerExpedienteCompleto(Long pacienteId) {
        // 1. Validar que el paciente exista en el sistema                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con ID: " + pacienteId+" en el sistema de historias clínicas"));
        Paciente paciente = pacienteRepository.buscarPorId(Math.toIntExact(pacienteId))
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "id", pacienteId.toString()));

        // 2. Buscar todas sus sesiones clínicas asociadas
        List<HistoriaClinica> sesiones = historiaRepository.buscarPorPacienteId(pacienteId);

        // 3. Retornar el expediente unificado de dominio
        return new ExpedienteClinico(paciente, sesiones);
    }
}