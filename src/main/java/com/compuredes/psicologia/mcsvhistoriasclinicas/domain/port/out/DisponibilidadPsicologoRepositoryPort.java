package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;

import java.util.List;

public interface DisponibilidadPsicologoRepositoryPort extends BaseRepositoryPort<DisponibilidadPsicologo, Integer> {

    List<DisponibilidadPsicologo> buscarPorPsicologo(Integer psicologoId);

    List<DisponibilidadPsicologo> buscarPorPsicologoYDia(Integer psicologoId, Integer diaSemana);
}