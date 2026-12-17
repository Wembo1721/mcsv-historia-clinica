package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.SlotDisponibleDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service.AgendaPsicologoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/psicologos")
@Tag(name = "Agenda Psicólogo", description = "Consulta de slots disponibles para psicólogos")
public class AgendaPsicologoController {

    private final AgendaPsicologoService agendaService;

    public AgendaPsicologoController(AgendaPsicologoService agendaService) {
        this.agendaService = agendaService;
    }

    @GetMapping("/{id}/slots-disponibles")
    @Operation(summary = "Listar slots libres para un psicólogo en una fecha")
    public List<SlotDisponibleDTO> listarSlotsDisponibles(
            @PathVariable Integer id,
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(name = "duracion", defaultValue = "30") int duracionMinutos) {

        final List<AgendaPsicologoService.SlotDisponible> slots;
        try {
            slots = agendaService.calcularSlotsDisponibles(id, fecha, duracionMinutos);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }

        return slots.stream().map(slot -> {
            SlotDisponibleDTO dto = new SlotDisponibleDTO();
            dto.setInicio(slot.getInicio());
            dto.setFin(slot.getFin());
            return dto;
        }).toList();
    }
}