package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PsicologoRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PsicologoEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper.PsicologoPersistenceMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaPsicologoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PsicologoRepositoryAdapter implements PsicologoRepositoryPort {

    private final JpaPsicologoRepository repository;
    private final PsicologoPersistenceMapper mapper;

    public PsicologoRepositoryAdapter(JpaPsicologoRepository repository,
                                      PsicologoPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Psicologo guardar(Psicologo psicologo) {
        PsicologoEntity entity = mapper.toEntity(psicologo);
        entity = repository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Psicologo> buscarPorId(Integer id) {
        return repository.findById(id).map(mapper::toDomain);
    }


    @Override
    public List<Psicologo> listar() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void eliminarPorId(Integer id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existePorId(Integer id) {
        return repository.existsById(id);
    }
}