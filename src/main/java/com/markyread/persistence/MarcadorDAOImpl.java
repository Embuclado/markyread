package com.markyread.persistence;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.Marcador;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MarcadorDAOImpl implements MarcadorDAO {

    @Override
    public boolean insertar(Marcador m) throws PersistenciaException {
        String sql = """
            INSERT INTO marcadores (
                id_marcador, codigo_publicacion, numero_pagina, titulo_seccion,
                cita_destacada, nota_personal, etiqueta, fecha_creacion
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getIdMarcador());
            ps.setString(2, m.getCodigoPublicacion());
            ps.setInt(3, m.getNumeroPagina());
            ps.setString(4, m.getTituloSeccion());
            ps.setString(5, m.getCitaDestacada());
            ps.setString(6, m.getNotaPersonal());
            ps.setString(7, m.getEtiqueta());
            ps.setDate(8, Date.valueOf(m.getFechaCreacion()));

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el marcador en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Marcador> listarPorPublicacion(String codigoPublicacion) throws PersistenciaException {
        String sql = "SELECT * FROM marcadores WHERE codigo_publicacion = ? ORDER BY numero_pagina ASC, id_marcador ASC";
        List<Marcador> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoPublicacion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Marcador(
                            rs.getString("id_marcador"),
                            rs.getString("codigo_publicacion"),
                            rs.getInt("numero_pagina"),
                            rs.getString("titulo_seccion"),
                            rs.getString("cita_destacada"),
                            rs.getString("nota_personal"),
                            rs.getString("etiqueta"),
                            rs.getDate("fecha_creacion").toLocalDate()
                    ));
                }
            }
            return lista;

        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al listar los marcadores de la publicación: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String idMarcador) throws PersistenciaException {
        String sql = "DELETE FROM marcadores WHERE id_marcador = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idMarcador);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el marcador en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarTodos() throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM marcadores";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar los marcadores: " + e.getMessage(), e);
        }
    }
}