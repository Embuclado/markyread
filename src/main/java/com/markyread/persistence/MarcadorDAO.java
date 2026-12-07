package com.markyread.persistence;

import com.markyread.exception.PersistenciaException;
import com.markyread.model.Marcador;
import java.util.List;

public interface MarcadorDAO {
    boolean insertar(Marcador marcador) throws PersistenciaException;
    List<Marcador> listarPorPublicacion(String codigoPublicacion) throws PersistenciaException;
    boolean eliminar(String idMarcador) throws PersistenciaException;
    int contarTodos() throws PersistenciaException;
}