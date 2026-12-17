package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.PacienteEstadoCambio;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteEstadoCambioRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEstadoCambioEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaPacienteEstadoCambioRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PacienteEstadoCambioRepositoryAdapter implements PacienteEstadoCambioRepositoryPort {

    private final JpaPacienteEstadoCambioRepository repository;

    public PacienteEstadoCambioRepositoryAdapter(JpaPacienteEstadoCambioRepository repository) {
        this.repository = repository;
    }

    private PacienteEstadoCambioEntity toEntity(PacienteEstadoCambio model) {
        if (model == null) {
            return null;
        }
        PacienteEstadoCambioEntity entity = new PacienteEstadoCambioEntity();
        entity.setId(model.getId());
        entity.setPacienteId(model.getPacienteId());
        entity.setEstadoAnterior(model.getEstadoAnterior());
        entity.setEstadoNuevo(model.getEstadoNuevo());
        entity.setFechaCambio(model.getFechaCambio());
        entity.setOrigen(model.getOrigen());
        return entity;
    }

    private PacienteEstadoCambio toDomain(PacienteEstadoCambioEntity entity) {
        if (entity == null) {
            return null;
        }
        PacienteEstadoCambio model = new PacienteEstadoCambio();
        model.setId(entity.getId());
        model.setPacienteId(entity.getPacienteId());
        model.setEstadoAnterior(entity.getEstadoAnterior());
        model.setEstadoNuevo(entity.getEstadoNuevo());
        model.setFechaCambio(entity.getFechaCambio());
        model.setOrigen(entity.getOrigen());
        return model;
    }

    @Override
    public PacienteEstadoCambio guardar(PacienteEstadoCambio model) {
        PacienteEstadoCambioEntity entity = toEntity(model);
        entity = repository.save(entity);
        return toDomain(entity);
    }

    @Override
    public Optional<PacienteEstadoCambio> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<PacienteEstadoCambio> listar() {
        return repository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void eliminarPorId(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existePorId(Long id) {
        return repository.existsById(id);
    }

    @Override
    public List<PacienteEstadoCambio> listarPorPaciente(Integer pacienteId) {
        return repository.findByPacienteIdOrderByFechaCambioDesc(pacienteId)
                .stream()
                .map(this::toDomain)
                .toList();
    }
}