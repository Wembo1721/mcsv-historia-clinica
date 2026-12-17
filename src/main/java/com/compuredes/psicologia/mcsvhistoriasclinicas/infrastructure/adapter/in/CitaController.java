package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.CitaDetalleResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.CitaRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.CitaResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PacienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.CitaMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.PacienteMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.PsicologoMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.ResourceNotFoundException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.CitaUseCase;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.PacienteUseCase;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.PsicologoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/citas")
@Tag(name = "Citas", description = "Gestión de citas")
public class CitaController {

    private final CitaUseCase citaUseCase;
    private final PacienteUseCase pacienteUseCase;
    private final PsicologoUseCase psicologoUseCase;
    private final CitaMapper mapper;
    private final PacienteMapper pacienteMapper;
    private final PsicologoMapper psicologoMapper;

    public CitaController(
            CitaUseCase citaUseCase,
            PacienteUseCase pacienteUseCase,
            PsicologoUseCase psicologoUseCase,
            CitaMapper mapper,
            PacienteMapper pacienteMapper,
            PsicologoMapper psicologoMapper) {
        this.citaUseCase = citaUseCase;
        this.pacienteUseCase = pacienteUseCase;
        this.psicologoUseCase = psicologoUseCase;
        this.mapper = mapper;
        this.pacienteMapper = pacienteMapper;
        this.psicologoMapper = psicologoMapper;
    }

    @PostMapping
    @Operation(summary = "Crear cita")
    public ResponseEntity<CitaResponseDTO> crear(@RequestBody CitaRequestDTO request) {
        Cita domain = mapper.toDomain(request);
        Cita saved = citaUseCase.crear(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cita por id")
    public ResponseEntity<CitaResponseDTO> obtenerPorId(@PathVariable Integer id) {
        Cita cita=citaUseCase.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con id: " + id));
        return ResponseEntity.ok(mapper.toDTO(cita));
    }

@GetMapping("/{id}/detalle")
@Operation(summary = "Obtener cita con paciente y psicólogo")
public ResponseEntity<CitaDetalleResponseDTO> obtenerDetalle(@PathVariable Integer id) {
    Cita cita = citaUseCase.obtenerPorId(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cita", "id", id.toString()));

    Paciente paciente = null;
    if (cita.getPacienteId() != null) {
        paciente = pacienteUseCase.obtenerPorId(cita.getPacienteId())
                .orElse(null);
    }

    Psicologo psicologo = null;
    if (cita.getPsicologoId() != null) {
        psicologo = psicologoUseCase.obtenerPorId(cita.getPsicologoId())
                .orElse(null);
    }

    CitaDetalleResponseDTO dto = new CitaDetalleResponseDTO();
    dto.setId(cita.getIdCit());
    dto.setPacienteId(cita.getPacienteId());
    dto.setPsicologoId(cita.getPsicologoId());
    dto.setFecha(cita.getFechaCita());
    dto.setEstado(cita.getEstado());
    dto.setMotivo(cita.getMotivo());
    dto.setObservacion(cita.getObservacion());
    dto.setCreadaPor(cita.getCreadaPor());
    dto.setFechaCreacion(cita.getFechaCreacion());

    dto.setPaciente(paciente != null ? pacienteMapper.toDTO(paciente) : null);
    dto.setPsicologo(psicologo != null ? psicologoMapper.toDTO(psicologo) : null);

    return ResponseEntity.ok(dto);
}

    @GetMapping
    @Operation(summary = "Listar citas")
    public List<CitaResponseDTO> listar() {
        return mapper.toDTOList(citaUseCase.listar());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cita")
    public ResponseEntity<CitaResponseDTO> actualizar(@PathVariable Integer id,
                                                      @RequestBody CitaRequestDTO request) {
        return citaUseCase.actualizar(id, mapper.toDomain(request))
                .map(cita -> ResponseEntity.ok(mapper.toDTO(cita)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cita")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (citaUseCase.eliminar(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/confirmar")
    @Operation(summary = "Confirmar asistencia a una cita")
    public ResponseEntity<CitaResponseDTO> confirmar(@PathVariable Integer id) {
        Cita cita = citaUseCase.confirmar(id);
        return ResponseEntity.ok(mapper.toDTO(cita));
    }

    @PutMapping("/{id}/reagendar")
    @Operation(summary = "Reagendar cita")
    public ResponseEntity<CitaResponseDTO> reagendar(
            @PathVariable Integer id,
            @RequestBody CitaRequestDTO request) {

        Cita cambios = mapper.toDomain(request);
        Cita cita = citaUseCase.reagendar(id, cambios);
        return ResponseEntity.ok(mapper.toDTO(cita));
    }

    @PutMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar cita")
    public ResponseEntity<CitaResponseDTO> cancelar(@PathVariable Integer id) {
        Cita cita = citaUseCase.cancelar(id);
        return ResponseEntity.ok(mapper.toDTO(cita));
    }

     @GetMapping("/psicologos/{id}")
     @Operation(summary = "Listar citas de un psicólogo en un rango de fechas")
     public List<CitaResponseDTO> listarPorPsicologo(
             @PathVariable Integer id,
             @RequestParam("desde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
             @RequestParam("hasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {

         return mapper.toDTOList(
                 citaUseCase.listarPorPsicologoYFechaEntre(id, desde, hasta)
         );
     }
    @GetMapping("/pacientes/{cedula}")
    @Operation(summary = "Listar historial de citas de un paciente por cédula")
    public List<CitaResponseDTO> listarHistorialPorCedula(@PathVariable String cedula) {

        // 1. Buscar el paciente por cédula
        Paciente paciente = pacienteUseCase.buscarPorCedula(cedula)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "cedula", cedula));

        // 2. Usar el idPa del paciente para buscar sus citas
        return mapper.toDTOList(
                citaUseCase.listarPorPaciente(paciente.getIdPa())
        );
    }

}