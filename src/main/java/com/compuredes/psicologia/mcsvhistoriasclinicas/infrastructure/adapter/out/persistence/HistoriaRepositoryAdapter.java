package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.HistoriaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.HistoriaEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper.HistoriaPersistenceMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaHistoriaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class HistoriaRepositoryAdapter implements HistoriaRepositoryPort {

    private final JpaHistoriaRepository repository;
    private final HistoriaPersistenceMapper mapper;

    public HistoriaRepositoryAdapter(JpaHistoriaRepository repository,
                                     HistoriaPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public HistoriaClinica guardar(HistoriaClinica historia) {
        HistoriaEntity entity = mapper.toEntity(historia);
        entity = repository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<HistoriaClinica> buscarPorId(Long id) {
        return repository.findById(id).map(mapper::toDomain);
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
    public List<HistoriaClinica> listar() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long contarPorPaciente(Integer pacienteId) {
        return repository.countByPaciente_IdPa(pacienteId);
    }

    // 🔥 MÉTODO IMPLEMENTADO DE FORMA CORRECTA INSIDE THE CLASS
    @Override
    public List<HistoriaClinica> buscarPorPacienteId(Long pacienteId) {
        List<HistoriaEntity> entities = repository.findByPaciente_IdPaOrderByFechaDesc(pacienteId);

        return entities.stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}