package com.markyread.persistence;

import com.markyread.exception.PersistenciaException;
import com.markyread.model.Publicacion;
import java.util.List;
import java.util.Optional;

public interface PublicacionDAO {
    boolean insertar(Publicacion publicacion) throws PersistenciaException;
    List<Publicacion> listarTodas() throws PersistenciaException;
    Optional<Publicacion> buscarPorCodigo(String codigo) throws PersistenciaException;
    boolean actualizar(Publicacion publicacion) throws PersistenciaException;
    boolean eliminar(String codigo) throws PersistenciaException;
}