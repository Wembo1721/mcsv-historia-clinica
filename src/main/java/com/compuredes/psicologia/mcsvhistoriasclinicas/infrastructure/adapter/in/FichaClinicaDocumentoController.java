package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResumenDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteUpdateDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.service.DocumentoPacienteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fichas-clinicas")
@Tag(name = "Fichas clínicas", description = "Gestión de fichas clínicas psicológicas")
public class FichaClinicaDocumentoController {
    private final DocumentoPacienteService service;

    public FichaClinicaDocumentoController(DocumentoPacienteService service) {
        this.service = service;
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<DocumentoPacienteResponseDTO>> listarPorPaciente(@PathVariable Integer pacienteId) {
        return ResponseEntity.ok(service.listarFichasClinicas(pacienteId));
    }

    @GetMapping("/paciente/{pacienteId}/resumen")
    public ResponseEntity<List<DocumentoPacienteResumenDTO>> listarResumenPorPaciente(
            @PathVariable Integer pacienteId
    ) {
        return ResponseEntity.ok(service.listarResumenFichasClinicas(pacienteId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentoPacienteResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerFichaClinica(id));
    }

    @PostMapping
    public ResponseEntity<DocumentoPacienteResponseDTO> crear(@RequestBody DocumentoPacienteRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearFichaClinica(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentoPacienteResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody DocumentoPacienteUpdateDTO request
    ) {
        return ResponseEntity.ok(service.actualizarFichaClinica(id, request));
    }
}
