package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResumenDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PlanPsicoterapeuticoRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PlanPsicoterapeuticoResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.service.DocumentoPacienteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/planes-psicoterapeuticos")
@Tag(name = "Planes psicoterapéuticos", description = "Gestión de planes psicoterapéuticos")
public class PlanPsicoterapeuticoController {
    private final DocumentoPacienteService service;

    public PlanPsicoterapeuticoController(DocumentoPacienteService service) {
        this.service = service;
    }

    @GetMapping({"/paciente/{pacienteId}", "/paciente/{pacienteId}/resumen"})
    public ResponseEntity<List<DocumentoPacienteResumenDTO>> listarResumenPorPaciente(
            @PathVariable Integer pacienteId
    ) {
        return ResponseEntity.ok(service.listarResumenPlanesPsicoterapeuticos(pacienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlanPsicoterapeuticoResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPlanPsicoterapeutico(id));
    }

    @PostMapping
    public ResponseEntity<PlanPsicoterapeuticoResponseDTO> crear(
            @RequestBody PlanPsicoterapeuticoRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearPlanPsicoterapeutico(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PlanPsicoterapeuticoResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody PlanPsicoterapeuticoRequestDTO request
    ) {
        return ResponseEntity.ok(service.actualizarPlanPsicoterapeutico(id, request));
    }
}
