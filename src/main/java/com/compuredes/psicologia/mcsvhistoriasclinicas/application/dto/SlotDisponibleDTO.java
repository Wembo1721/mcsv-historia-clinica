package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SlotDisponibleDTO {
    private LocalDateTime inicio;
    private LocalDateTime fin;
}