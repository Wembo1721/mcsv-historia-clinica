package com.compuredes.psicologia.mcsvhistoriasclinicas.application.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResumenDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteUpdateDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PlanPsicoterapeuticoRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PlanPsicoterapeuticoResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PlanSesionRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PlanSesionResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.ResourceNotFoundException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.FichaClinicaDocumentoEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PlanPsicoterapeuticoEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PlanSesionEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaFichaClinicaDocumentoRepository;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaPacienteRepository;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaPlanPsicoterapeuticoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Service
public class DocumentoPacienteService {
    private final JpaFichaClinicaDocumentoRepository fichasClinicas;
    private final JpaPlanPsicoterapeuticoRepository planesPsicoterapeuticos;
    private final JpaPacienteRepository pacientes;

    public DocumentoPacienteService(
            JpaFichaClinicaDocumentoRepository fichasClinicas,
            JpaPlanPsicoterapeuticoRepository planesPsicoterapeuticos,
            JpaPacienteRepository pacientes
    ) {
        this.fichasClinicas = fichasClinicas;
        this.planesPsicoterapeuticos = planesPsicoterapeuticos;
        this.pacientes = pacientes;
    }

    @Transactional(readOnly = true)
    public List<DocumentoPacienteResponseDTO> listarFichasClinicas(Integer pacienteId) {
        requirePatient(pacienteId);
        return fichasClinicas.findByPaciente_IdPaOrderByCreadoEnDesc(pacienteId).stream()
                .map(DocumentoPacienteService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentoPacienteResumenDTO> listarResumenFichasClinicas(Integer pacienteId) {
        requirePatient(pacienteId);
        return fichasClinicas.findSummaryByPatientId(pacienteId);
    }

    @Transactional(readOnly = true)
    public DocumentoPacienteResponseDTO obtenerFichaClinica(Long id) {
        FichaClinicaDocumentoEntity entity = fichasClinicas.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ficha clínica", "id", id.toString()));
        return toResponse(entity);
    }

    @Transactional
    public DocumentoPacienteResponseDTO crearFichaClinica(DocumentoPacienteRequestDTO request) {
        validateRequest(request);
        FichaClinicaDocumentoEntity entity = new FichaClinicaDocumentoEntity();
        entity.setPaciente(requirePatient(request.pacienteId()));
        entity.setResponsable(entity.getPaciente().getResponsable());
        entity.setPsicologoId(request.psicologoId());
        entity.setDatos(request.datos());
        return toResponse(fichasClinicas.save(entity));
    }

    @Transactional
    public DocumentoPacienteResponseDTO actualizarFichaClinica(Long id, DocumentoPacienteUpdateDTO request) {
        validateRequest(request);
        FichaClinicaDocumentoEntity entity = fichasClinicas.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ficha clínica", "id", id.toString()));
        entity.setDatos(request.datos());
        return toResponse(fichasClinicas.save(entity));
    }

    @Transactional(readOnly = true)
    public List<DocumentoPacienteResumenDTO> listarResumenPlanesPsicoterapeuticos(Integer pacienteId) {
        requirePatient(pacienteId);
        return planesPsicoterapeuticos.findSummaryByPatientId(pacienteId);
    }

    @Transactional(readOnly = true)
    public PlanPsicoterapeuticoResponseDTO obtenerPlanPsicoterapeutico(Long id) {
        PlanPsicoterapeuticoEntity entity = planesPsicoterapeuticos.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan psicoterapéutico", "id", id.toString()));
        return toPlanResponse(entity);
    }

    @Transactional
    public PlanPsicoterapeuticoResponseDTO crearPlanPsicoterapeutico(PlanPsicoterapeuticoRequestDTO request) {
        validatePlanRequest(request);
        PlanPsicoterapeuticoEntity entity = new PlanPsicoterapeuticoEntity();
        entity.setPaciente(requirePatient(request.pacienteId()));
        entity.setPsicologoId(request.psicologoId());
        updatePlanFields(entity, request);
        updateSessions(entity, request.sesiones());
        return toPlanResponse(planesPsicoterapeuticos.save(entity));
    }

    @Transactional
    public PlanPsicoterapeuticoResponseDTO actualizarPlanPsicoterapeutico(Long id, PlanPsicoterapeuticoRequestDTO request) {
        validatePlanRequest(request);
        PlanPsicoterapeuticoEntity entity = planesPsicoterapeuticos.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan psicoterapéutico", "id", id.toString()));
        if (request.pacienteId() != null && !request.pacienteId().equals(entity.getPaciente().getIdPa())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El paciente no corresponde al plan.");
        }
        updatePlanFields(entity, request);
        updateSessions(entity, request.sesiones());
        return toPlanResponse(planesPsicoterapeuticos.save(entity));
    }

    private void validatePlanRequest(PlanPsicoterapeuticoRequestDTO request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud del plan es obligatoria.");
        }
        if (request.sesiones() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las sesiones deben enviarse como una lista.");
        }
        Set<Short> sessionNumbers = new HashSet<>();
        for (PlanSesionRequestDTO session : request.sesiones()) {
            if (session == null || session.numeroSesion() == null || session.numeroSesion() < 1
                    || session.mesProgramado() == null || session.mesProgramado().getDayOfMonth() != 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cada sesión requiere un número válido y el primer día del mes programado."
                );
            }
            if (!sessionNumbers.add(session.numeroSesion())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede repetir el número de sesión.");
            }
            if (session.titulo() == null || session.titulo().isBlank()
                    || session.participantes() == null || session.participantes().isBlank()
                    || session.objetivo() == null || session.objetivo().isBlank()
                    || session.actividades() == null || session.actividades().isBlank()
                    || session.indicadores() == null || session.indicadores().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cada sesión requiere título, participantes, objetivo, actividades e indicadores."
                );
            }
        }
    }

    private void updatePlanFields(PlanPsicoterapeuticoEntity entity, PlanPsicoterapeuticoRequestDTO request) {
        entity.setFechaPrimeraSesion(request.fechaPrimeraSesion());
        entity.setFechaHistoriaClinica(request.fechaHistoriaClinica());
        entity.setMotivoConsulta(request.motivoConsulta());
        entity.setObjetivoPlan(request.objetivoPlan());
        entity.setImpresionDiagnostica(request.impresionDiagnostica());
        if (request.psicologoId() != null) {
            entity.setPsicologoId(request.psicologoId());
        }
    }

    private void updateSessions(PlanPsicoterapeuticoEntity plan, List<PlanSesionRequestDTO> requests) {
        List<PlanSesionEntity> remaining = new ArrayList<>(plan.getSesiones());
        for (PlanSesionRequestDTO request : requests) {
            PlanSesionEntity session;
            if (request.id() == null) {
                session = new PlanSesionEntity();
                session.setPlan(plan);
                plan.getSesiones().add(session);
            } else {
                session = remaining.stream()
                        .filter(existing -> existing.getId().equals(request.id()))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "La sesión no pertenece al plan que se está actualizando."
                        ));
                remaining.remove(session);
            }
            session.setNumeroSesion(request.numeroSesion());
            session.setMesProgramado(request.mesProgramado());
            session.setTitulo(request.titulo().trim());
            session.setParticipantes(request.participantes().trim());
            session.setObjetivo(request.objetivo().trim());
            session.setActividades(request.actividades().trim());
            session.setIndicadores(request.indicadores().trim());
        }
        plan.getSesiones().removeAll(remaining);
    }

    private PacienteEntity requirePatient(Integer pacienteId) {
        if (pacienteId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El paciente es obligatorio.");
        }
        return pacientes.findById(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "id", pacienteId.toString()));
    }

    private void validateData(Map<String, Object> datos) {
        if (datos == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los datos deben ser un objeto JSON.");
        }
    }

    private void validateRequest(DocumentoPacienteRequestDTO request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud es obligatoria.");
        }
        validateData(request.datos());
    }

    private void validateRequest(DocumentoPacienteUpdateDTO request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud es obligatoria.");
        }
        validateData(request.datos());
    }

    private static DocumentoPacienteResponseDTO toResponse(FichaClinicaDocumentoEntity entity) {
        return new DocumentoPacienteResponseDTO(
                entity.getId(),
                entity.getPaciente().getIdPa(),
                entity.getResponsable() == null ? null : entity.getResponsable().getIdResponsable(),
                entity.getPsicologoId(),
                entity.getDatos(),
                entity.getCreadoEn(),
                entity.getActualizadoEn()
        );
    }

    private static PlanPsicoterapeuticoResponseDTO toPlanResponse(PlanPsicoterapeuticoEntity entity) {
        List<PlanSesionResponseDTO> sessions = entity.getSesiones().stream()
                .sorted((first, second) -> first.getNumeroSesion().compareTo(second.getNumeroSesion()))
                .map(session -> new PlanSesionResponseDTO(
                        session.getId(),
                        session.getNumeroSesion(),
                        session.getMesProgramado(),
                        session.getTitulo(),
                        session.getParticipantes(),
                        session.getObjetivo(),
                        session.getActividades(),
                        session.getIndicadores()
                ))
                .toList();
        return new PlanPsicoterapeuticoResponseDTO(
                entity.getId(),
                entity.getPaciente().getIdPa(),
                entity.getPsicologoId(),
                entity.getFechaPrimeraSesion(),
                entity.getFechaHistoriaClinica(),
                entity.getMotivoConsulta(),
                entity.getObjetivoPlan(),
                entity.getImpresionDiagnostica(),
                entity.getCreadoEn(),
                entity.getActualizadoEn(),
                sessions
        );
    }
}
