package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PsicologoRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PsicologoResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper.PsicologoMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/psicologos")
@Tag(name = "Psicologos", description = "Gestion de psicologos")
public class PsicologoController {

    private final PsicologoUseCase psicologoUseCase;
    private final PsicologoMapper mapper;

    public PsicologoController(PsicologoUseCase psicologoUseCase, PsicologoMapper mapper) {
        this.psicologoUseCase = psicologoUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Crear psicologo")
    public ResponseEntity<PsicologoResponseDTO> crear(@RequestBody PsicologoRequestDTO request) {
        Psicologo creado = psicologoUseCase.crear(mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(creado));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener psicologo por id")
    public ResponseEntity<PsicologoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return psicologoUseCase.obtenerPorId(id)
                .map(psicologo -> ResponseEntity.ok(mapper.toDTO(psicologo)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Listar psicologos")
    public List<PsicologoResponseDTO> listar() {
        return mapper.toDTOList(psicologoUseCase.listar());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar psicologo")
    public ResponseEntity<PsicologoResponseDTO> actualizar(@PathVariable Integer id,
                                                           @RequestBody PsicologoRequestDTO request) {
        return psicologoUseCase.actualizar(id, mapper.toDomain(request))
                .map(psicologo -> ResponseEntity.ok(mapper.toDTO(psicologo)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar psicologo")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        boolean eliminado = psicologoUseCase.eliminar(id);
        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

}