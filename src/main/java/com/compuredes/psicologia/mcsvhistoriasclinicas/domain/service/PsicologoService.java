package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.*;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PsicologoRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PsicologoService extends BaseCrudService<Psicologo, Integer> implements PsicologoUseCase {

    private final PsicologoRepositoryPort psicologoRepository;

    public PsicologoService(PsicologoRepositoryPort psicologoRepository) {
        super(psicologoRepository);
        this.psicologoRepository = psicologoRepository;
    }

    @Override
    public Psicologo crear(Psicologo psicologo) {
        return super.crear(psicologo);
    }

    @Override
    public Optional<Psicologo> obtenerPorId(Integer id) {
        return repository.buscarPorId(id);
    }

    @Override
    protected Psicologo merge(Psicologo actual, Psicologo cambios) {
        actual.setNombres(cambios.getNombres());
        actual.setApellidos(cambios.getApellidos());
        actual.setEspecialidad(cambios.getEspecialidad());
        actual.setTelefono(cambios.getTelefono());
        actual.setEmail(cambios.getEmail());
        return actual;
    }

    @Override
    public List<Psicologo> listar() {
        return repository.listar();
    }


    @Override
    public boolean eliminar(Integer id) {
        if (!repository.existePorId(id)) {
            return false;
        }
        repository.eliminarPorId(id);
        return true;
    }
}
