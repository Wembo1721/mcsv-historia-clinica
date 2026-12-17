package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import java.util.List;
import java.util.Optional;

public interface BaseRepositoryPort<T, ID> {
    T guardar(T model);
    Optional<T> buscarPorId(ID id);
    List<T> listar();
    void eliminarPorId(ID id);
    boolean existePorId(ID id);
}