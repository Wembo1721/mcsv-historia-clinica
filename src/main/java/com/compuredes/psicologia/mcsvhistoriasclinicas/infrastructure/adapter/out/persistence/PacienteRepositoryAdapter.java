package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper.PacientePersistenceMapper;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository.JpaPacienteRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PacienteRepositoryAdapter implements PacienteRepositoryPort {

    private final JpaPacienteRepository repository;
    private final PacientePersistenceMapper mapper;

    public PacienteRepositoryAdapter(JpaPacienteRepository repository, PacientePersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Paciente guardar(Paciente paciente) {
        PacienteEntity entity = mapper.toEntity(paciente);
        entity = repository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Paciente> buscarPorId(Integer id) {
        return repository.findById(id).map(mapper::toDomain);
    }



    @Override
    public List<Paciente> listar() {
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
    public Optional<Paciente> buscarPorCedula(String cedula) {
        return repository.findByCedula(cedula).map(mapper::toDomain);
    }
    @Override
    public List<Paciente> buscarPorApellidos(String apellidos) {
        return repository.findByApellidosContainingIgnoreCase(apellidos).stream()
                .map(mapper::toDomain)
                .toList();
    }
    @Override
    public List<Paciente> listarEnTratamiento() {
        return repository.findByEstadoIgnoreCase("en_tratamiento").stream()
                .map(mapper::toDomain)
                .toList();
    }
}
