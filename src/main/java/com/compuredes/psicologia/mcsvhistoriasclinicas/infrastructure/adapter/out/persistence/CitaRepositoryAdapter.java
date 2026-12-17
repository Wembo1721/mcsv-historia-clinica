package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.CitaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.CitaEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper.CitaPersistenceMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaCitaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class CitaRepositoryAdapter implements CitaRepositoryPort {


    private final JpaCitaRepository repository;
    private final CitaPersistenceMapper mapper;

    public CitaRepositoryAdapter(JpaCitaRepository repository,
                                CitaPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Cita guardar(Cita cita) {
        CitaEntity entity = mapper.toEntity(cita);
        entity = repository.save(entity);
        return mapper.toDomain(entity);
    }
    @Override
    public Optional<Cita> buscarPorId(Integer id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Cita> listar() {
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


    @Override
    public List<Cita> buscarPendientesEntre(LocalDateTime desde, LocalDateTime hasta) {
        return repository
                .findByEstadoAndFechaCitaBetween("PENDIENTE", desde, hasta)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }


    @Override
    public List<Cita> buscarPorPsicologoYFechaEntre(Integer psicologoId, LocalDateTime desde, LocalDateTime hasta) {
        return repository
                .findByPsicologo_IdPsiAndFechaCitaBetween(psicologoId, desde, hasta)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
    @Override
    public List<Cita> buscarPorPaciente(Integer pacienteId) {
        return repository
                .findByPaciente_IdPaOrderByFechaCitaDesc(pacienteId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

}
