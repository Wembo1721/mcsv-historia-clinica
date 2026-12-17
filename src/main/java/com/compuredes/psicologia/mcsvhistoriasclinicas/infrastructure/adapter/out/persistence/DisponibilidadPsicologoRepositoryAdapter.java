// DisponibilidadPsicologoRepositoryAdapter.java
package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.DisponibilidadPsicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.DisponibilidadPsicologoRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.DisponibilidadPsicologoEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaDisponibilidadPsicologoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class DisponibilidadPsicologoRepositoryAdapter implements DisponibilidadPsicologoRepositoryPort {

    private final JpaDisponibilidadPsicologoRepository repository;

    public DisponibilidadPsicologoRepositoryAdapter(JpaDisponibilidadPsicologoRepository repository) {
        this.repository = repository;
    }

    private DisponibilidadPsicologoEntity toEntity(DisponibilidadPsicologo model) {
        if (model == null) return null;
        DisponibilidadPsicologoEntity e = new DisponibilidadPsicologoEntity();
        e.setIdDps(model.getIdDps());
        e.setPsicologoId(model.getPsicologoId());
        e.setDiaSemana(model.getDiaSemana());
        e.setHoraInicio(model.getHoraInicio());
        e.setHoraFin(model.getHoraFin());
        return e;
    }

    private DisponibilidadPsicologo toDomain(DisponibilidadPsicologoEntity e) {
        if (e == null) return null;
        DisponibilidadPsicologo m = new DisponibilidadPsicologo();
        m.setIdDps(e.getIdDps());
        m.setPsicologoId(e.getPsicologoId());
        m.setDiaSemana(e.getDiaSemana());
        m.setHoraInicio(e.getHoraInicio());
        m.setHoraFin(e.getHoraFin());
        return m;
    }

    @Override
    public DisponibilidadPsicologo guardar(DisponibilidadPsicologo model) {
        DisponibilidadPsicologoEntity entity = toEntity(model);
        entity = repository.save(entity);
        return toDomain(entity);
    }

    @Override
    public Optional<DisponibilidadPsicologo> buscarPorId(Integer id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<DisponibilidadPsicologo> listar() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void eliminarPorId(Integer id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existePorId(Integer id) {
        return repository.existsById(id);
    }

    @Override
    public List<DisponibilidadPsicologo> buscarPorPsicologo(Integer psicologoId) {
        return repository.findByPsicologoId(psicologoId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<DisponibilidadPsicologo> buscarPorPsicologoYDia(Integer psicologoId, Integer diaSemana) {
        return repository.findByPsicologoIdAndDiaSemana(psicologoId, diaSemana)
                .stream()
                .map(this::toDomain)
                .toList();
    }
}