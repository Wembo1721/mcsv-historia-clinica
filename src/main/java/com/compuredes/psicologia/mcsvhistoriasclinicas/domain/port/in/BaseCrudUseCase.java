package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in;

import java.util.List;
import java.util.Optional;

public interface BaseCrudUseCase<T, ID> {
    T crear(T model);
    Optional<T> obtenerPorId(ID id);
    List<T> listar();
    Optional<T> actualizar(ID id, T cambios);
    boolean eliminar(ID id);
}