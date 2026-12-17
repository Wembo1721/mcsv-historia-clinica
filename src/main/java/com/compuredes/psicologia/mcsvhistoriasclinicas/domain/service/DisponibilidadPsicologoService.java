// DisponibilidadPsicologoService.java
package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.DisponibilidadPsicologoUseCase;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.DisponibilidadPsicologoRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisponibilidadPsicologoService implements DisponibilidadPsicologoUseCase {

    private final DisponibilidadPsicologoRepositoryPort repository;

    public DisponibilidadPsicologoService(DisponibilidadPsicologoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public DisponibilidadPsicologo registrar(DisponibilidadPsicologo disponibilidad) {
        return repository.guardar(disponibilidad);
    }

    @Override
    public List<DisponibilidadPsicologo> listarPorPsicologo(Integer psicologoId) {
        return repository.buscarPorPsicologo(psicologoId);
    }

    @Override
    public List<DisponibilidadPsicologo> listarPorPsicologoYDia(Integer psicologoId, Integer diaSemana) {
        return repository.buscarPorPsicologoYDia(psicologoId, diaSemana);
    }

    @Override
    public void eliminar(Integer id) {
        repository.eliminarPorId(id);
    }
}