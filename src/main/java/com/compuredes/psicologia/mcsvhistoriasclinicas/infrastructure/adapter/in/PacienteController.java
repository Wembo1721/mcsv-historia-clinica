package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;


import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PacienteRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PacienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.PacienteMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.ResourceNotFoundException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.PacienteEstadoCambio;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.*;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service.AuditoriaEstadoPacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pacientes")
@Tag(name = "Pacientes", description = "Gestion de pacientes")
public class PacienteController {

    private final PacienteUseCase pacienteUseCase;
    private final PacienteMapper mapper;
    private  final AuditoriaEstadoPacienteService auditoriaEstadoPacienteService;

    public PacienteController(PacienteUseCase pacienteUseCase, PacienteMapper mapper,
                              AuditoriaEstadoPacienteService auditoriaEstadoPacienteService) {
        this.pacienteUseCase = pacienteUseCase;
        this.mapper = mapper;
        this.auditoriaEstadoPacienteService = auditoriaEstadoPacienteService;
    }

    @PostMapping
    @Operation(summary = "Crear paciente")
    public ResponseEntity<PacienteResponseDTO> crear(@RequestBody PacienteRequestDTO request) {
        Paciente creado = pacienteUseCase.crear(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(creado));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener paciente por id")
    public ResponseEntity<PacienteResponseDTO> obtenerPorId(@PathVariable Integer id) {
            Paciente paciente = pacienteUseCase.obtenerPorId(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Paciente", "id", id.toString()));
            return ResponseEntity.ok(mapper.toDTO(paciente));
    }

    @GetMapping("/cedula/{cedula}")
    @Operation(summary = "Obtener paciente por cédula")
    public ResponseEntity<PacienteResponseDTO> buscarPorCedula(@PathVariable String cedula) {
        Paciente paciente = pacienteUseCase.buscarPorCedula(cedula)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "cedula", cedula));
        return ResponseEntity.ok(mapper.toDTO(paciente));
    }

    @GetMapping("/apellidos/{apellidos}")
    @Operation(summary = "Buscar pacientes por apellidos (búsqueda parcial)")
    public ResponseEntity<List<PacienteResponseDTO>> buscarPorApellidos(@PathVariable String apellidos) {
        List<Paciente> pacientes = pacienteUseCase.buscarPorApellidos(apellidos);
        return ResponseEntity.ok(mapper.toDTOList(pacientes));
    }


    @GetMapping()
    @Operation(summary = "Listar pacientes")
    public List<PacienteResponseDTO> listar() {
        return mapper.toDTOList(pacienteUseCase.listar());
    }

    @GetMapping("/en-tratamiento")
    @Operation(summary = "Listar pacientes en tratamiento")
    public List<PacienteResponseDTO> listarEnTratamiento() {
        return mapper.toDTOList(pacienteUseCase.listarEnTratamiento());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar paciente")
    public ResponseEntity<PacienteResponseDTO> actualizar(@PathVariable Integer id,
                                                          @RequestBody PacienteRequestDTO request) {
        return pacienteUseCase.actualizar(id, mapper.toDomain(request))
                .map(paciente -> ResponseEntity.ok(mapper.toDTO(paciente)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar paciente")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        boolean eliminado = pacienteUseCase.eliminar(id);
        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

@PostMapping("/{id}/alta")
@Operation(summary = "Dar de alta al paciente")
public ResponseEntity<PacienteResponseDTO> darAlta(@PathVariable Integer id) {
    Paciente actualizado = pacienteUseCase.cambiarEstadoPorId(id, "ALTA", "PACIENTE_ALTA");
    return ResponseEntity.ok(mapper.toDTO(actualizado));
}

@PostMapping("/{id}/en-tratamiento")
@Operation(summary = "Marcar paciente como EN_TRATAMIENTO")
public ResponseEntity<PacienteResponseDTO> marcarEnTratamiento(@PathVariable Integer id) {
    Paciente actualizado = pacienteUseCase.cambiarEstadoPorId(id, "EN_TRATAMIENTO", "PACIENTE_EN_TRATAMIENTO");
    return ResponseEntity.ok(mapper.toDTO(actualizado));
}

@PostMapping("/{id}/activar")
@Operation(summary = "Reactivar paciente a estado ACTIVO")
public ResponseEntity<PacienteResponseDTO> activar(@PathVariable Integer id) {
    Paciente actualizado = pacienteUseCase.cambiarEstadoPorId(id, "ACTIVO", "PACIENTE_ACTIVAR");
    return ResponseEntity.ok(mapper.toDTO(actualizado));
}

    @GetMapping("/{id}/estados")
    @Operation(summary = "Historial de cambios de estado del paciente")
    public ResponseEntity<List<PacienteEstadoCambio>> historialEstados(@PathVariable Integer id) {

        // Opcional pero recomendable: verificar que el paciente exista
        pacienteUseCase.obtenerPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "id", id.toString()));

        List<PacienteEstadoCambio> cambios = auditoriaEstadoPacienteService.obtenerHistorial(id);
        return ResponseEntity.ok(cambios);
    }

@PostMapping("/cedula/{cedula}/alta")
@Operation(summary = "Dar de alta al paciente por cédula")
public ResponseEntity<PacienteResponseDTO> darAltaPorCedula(@PathVariable String cedula) {
    Paciente actualizado = pacienteUseCase.cambiarEstadoPorCedula(cedula, "ALTA", "PACIENTE_ALTA");
    return ResponseEntity.ok(mapper.toDTO(actualizado));
}

@PostMapping("/cedula/{cedula}/en-tratamiento")
@Operation(summary = "Marcar paciente como EN_TRATAMIENTO por cédula")
public ResponseEntity<PacienteResponseDTO> marcarEnTratamientoPorCedula(@PathVariable String cedula) {
    Paciente actualizado = pacienteUseCase.cambiarEstadoPorCedula(cedula, "EN_TRATAMIENTO", "PACIENTE_EN_TRATAMIENTO");
    return ResponseEntity.ok(mapper.toDTO(actualizado));
}

@PostMapping("/cedula/{cedula}/activar")
@Operation(summary = "Reactivar paciente a estado ACTIVO por cédula")
public ResponseEntity<PacienteResponseDTO> activarPorCedula(@PathVariable String cedula) {
    Paciente actualizado = pacienteUseCase.cambiarEstadoPorCedula(cedula, "ACTIVO", "PACIENTE_ACTIVAR");
    return ResponseEntity.ok(mapper.toDTO(actualizado));
}
@GetMapping("/cedula/{cedula}/estados")
@Operation(summary = "Historial de cambios de estado del paciente por cédula")
public ResponseEntity<List<PacienteEstadoCambio>> historialEstadosPorCedula(@PathVariable String cedula) {

    // 1. Buscar paciente por cédula
    Paciente paciente = pacienteUseCase.buscarPorCedula(cedula)
            .orElseThrow(() -> new ResourceNotFoundException("Paciente", "cedula", cedula));

    // 2. Usar su idPa para consultar el historial
    List<PacienteEstadoCambio> cambios = auditoriaEstadoPacienteService.obtenerHistorial(paciente.getIdPa());

    return ResponseEntity.ok(cambios);
}
}
