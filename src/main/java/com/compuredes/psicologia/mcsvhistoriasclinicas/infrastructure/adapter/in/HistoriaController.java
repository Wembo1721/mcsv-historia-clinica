package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.ExpedienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.HistoriaRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.HistoriaResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PacienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.HistoriaMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.PacienteMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.ExpedienteClinico;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.HistoriaClinicaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/historias")
@Tag(name = "Historias Clínicas", description = "Gestión de historias clínicas")
public class HistoriaController {

    private final PacienteMapper pacienteMapper;
    private final HistoriaClinicaUseCase historiaUseCase;
    private final HistoriaMapper mapper;

    public HistoriaController(PacienteMapper pacienteMapper, HistoriaClinicaUseCase historiaUseCase, HistoriaMapper mapper) {
        this.pacienteMapper = pacienteMapper;
        this.historiaUseCase = historiaUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Crear una nueva historia clínica")
    public ResponseEntity<HistoriaResponseDTO> crear(@RequestBody HistoriaRequestDTO request) {
        HistoriaClinica domain = mapper.toDomain(request);
        HistoriaClinica saved = historiaUseCase.crear(domain);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una historia clínica por su ID")
    public ResponseEntity<HistoriaResponseDTO> obtenerPorId(@PathVariable("id") Long id) {
        return historiaUseCase.obtenerPorId(id)
                .map(mapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar todas las historias clínicas")
    public ResponseEntity<List<HistoriaResponseDTO>> listar() {
        List<HistoriaClinica> historias = historiaUseCase.listar();
        return ResponseEntity.ok(mapper.toDTOList(historias));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una historia clínica existente")
    public ResponseEntity<HistoriaResponseDTO> actualizar(
            @PathVariable("id") Long id,
            @RequestBody HistoriaRequestDTO request
    ) {
        HistoriaClinica cambios = mapper.toDomain(request);
        return historiaUseCase.actualizar(id, cambios)
                .map(mapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una historia clínica")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Long id) {
        boolean eliminado = historiaUseCase.eliminar(id);
        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paciente/{pacienteId}/expediente")
    public ResponseEntity<ExpedienteResponseDTO> obtenerExpedienteCompleto(@PathVariable Long pacienteId) {
        // 1. Invocar el caso de uso del dominio
        ExpedienteClinico expediente = historiaUseCase.obtenerExpedienteCompleto(pacienteId);

        // 2. Transformar los modelos de dominio a DTOs de la capa de aplicación
        PacienteResponseDTO pacienteDTO = pacienteMapper.toDTO(expediente.getPaciente());

        List<HistoriaResponseDTO> sesionesDTO = expediente.getHistorialDeSesiones().stream()
                .map(mapper::toDTO) // Usa tu HistoriaMapper de aplicación
                .collect(Collectors.toList());

        // 3. Retornar la estructura unificada
        return ResponseEntity.ok(new ExpedienteResponseDTO(pacienteDTO, sesionesDTO));
    }
}
