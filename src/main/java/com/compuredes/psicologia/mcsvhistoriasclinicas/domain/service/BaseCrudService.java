package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.BaseCrudUseCase;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.BaseRepositoryPort;

import java.util.List;
import java.util.Optional;

public abstract class BaseCrudService<T, ID> implements BaseCrudUseCase<T, ID> {

    protected final BaseRepositoryPort<T, ID> repository;

    protected BaseCrudService(BaseRepositoryPort<T, ID> repository) {
        this.repository = repository;
    }

    @Override
    public T crear(T model) {
        return repository.guardar(model);
    }

    @Override
    public Optional<T> obtenerPorId(ID id) {
        return repository.buscarPorId(id);
    }

    @Override
    public List<T> listar() {
        return repository.listar();
    }

    @Override
    public Optional<T> actualizar(ID id, T cambios) {
        return repository.buscarPorId(id)
                .map(actual -> repository.guardar(merge(actual, cambios)));
    }

    @Override
    public boolean eliminar(ID id) {
        if (!repository.existePorId(id)) return false;
        repository.eliminarPorId(id);
        return true;
    }

    protected abstract T merge(T actual, T cambios);
}