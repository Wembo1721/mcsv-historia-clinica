package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;

import java.util.List;

public interface DisponibilidadPsicologoUseCase {

    DisponibilidadPsicologo registrar(DisponibilidadPsicologo disponibilidad);

    List<DisponibilidadPsicologo> listarPorPsicologo(Integer psicologoId);

    List<DisponibilidadPsicologo> listarPorPsicologoYDia(Integer psicologoId, Integer diaSemana);

    void eliminar(Integer id);
}