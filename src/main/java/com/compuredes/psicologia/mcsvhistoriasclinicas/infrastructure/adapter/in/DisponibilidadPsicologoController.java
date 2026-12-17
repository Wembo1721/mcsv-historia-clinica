package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.DisponibilidadPsicologoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/psicologos/{psicologoId}/disponibilidades")
@Tag(name = "Disponibilidad Psicólogo", description = "Gestión de disponibilidad de psicólogos")
public class DisponibilidadPsicologoController {

    private final DisponibilidadPsicologoUseCase disponibilidadUseCase;

    public DisponibilidadPsicologoController(DisponibilidadPsicologoUseCase disponibilidadUseCase) {
        this.disponibilidadUseCase = disponibilidadUseCase;
    }

    @PostMapping
    @Operation(summary = "Registrar disponibilidad para un psicólogo")
    public ResponseEntity<DisponibilidadPsicologo> crear(
            @PathVariable Integer psicologoId,
            @RequestBody DisponibilidadPsicologo body) {

        body.setPsicologoId(psicologoId);
        DisponibilidadPsicologo creada = disponibilidadUseCase.registrar(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    @Operation(summary = "Listar disponibilidad de un psicólogo")
    public ResponseEntity<List<DisponibilidadPsicologo>> listar(@PathVariable Integer psicologoId) {
        return ResponseEntity.ok(disponibilidadUseCase.listarPorPsicologo(psicologoId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un bloque de disponibilidad")
    public ResponseEntity<Void> eliminar(@PathVariable Integer psicologoId, @PathVariable Integer id) {
        disponibilidadUseCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}