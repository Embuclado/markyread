package com.markyread.persistence;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PublicacionDAOImpl implements PublicacionDAO {

    @Override
    public boolean insertar(Publicacion p) throws PersistenciaException {
        String sql = """
            INSERT INTO publicaciones (
                codigo, tipo_publicacion, titulo, autor, total_paginas, pagina_actual,
                ruta_archivo, estado, area_tematica, nivel_dificultad,
                genero_literario, idioma_original, anio_publicacion, indexacion
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(3, p.getTitulo());
            ps.setString(4, p.getAutor());
            ps.setInt(5, p.getTotalPaginas());
            ps.setInt(6, p.getPaginaActual());
            ps.setString(7, p.getRutaArchivo());
            ps.setString(8, p.getEstado().name());

            // Inicializamos en NULL las columnas exclusivas de cada subtipo
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.VARCHAR);

            if (p instanceof LibroTecnico lt) {
                ps.setString(2, "TECNICO");
                ps.setString(9, lt.getAreaTematica());
                ps.setString(10, lt.getNivelDificultad());
            } else if (p instanceof LibroLiterario ll) {
                ps.setString(2, "LITERARIO");
                ps.setString(11, ll.getGeneroLiterario());
                ps.setString(12, ll.getIdiomaOriginal());
            } else if (p instanceof ArticuloAcademico aa) {
                ps.setString(2, "ACADEMICO");
                ps.setInt(13, aa.getAnioPublicacion());
                ps.setString(14, aa.getIndexacion());
            }

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la publicación en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Publicacion> listarTodas() throws PersistenciaException {
        String sql = "SELECT * FROM publicaciones ORDER BY codigo ASC";
        List<Publicacion> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
            return lista;

        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al listar las publicaciones desde MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Publicacion> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT * FROM publicaciones WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
            return Optional.empty();

        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al buscar la publicación por código: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Publicacion p) throws PersistenciaException {
        String sql = """
            UPDATE publicaciones SET
                titulo = ?, autor = ?, total_paginas = ?, pagina_actual = ?,
                ruta_archivo = ?, estado = ?, area_tematica = ?, nivel_dificultad = ?,
                genero_literario = ?, idioma_original = ?, anio_publicacion = ?, indexacion = ?
            WHERE codigo = ?
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getTitulo());
            ps.setString(2, p.getAutor());
            ps.setInt(3, p.getTotalPaginas());
            ps.setInt(4, p.getPaginaActual());
            ps.setString(5, p.getRutaArchivo());
            ps.setString(6, p.getEstado().name());

            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.INTEGER);
            ps.setNull(12, Types.VARCHAR);

            if (p instanceof LibroTecnico lt) {
                ps.setString(7, lt.getAreaTematica());
                ps.setString(8, lt.getNivelDificultad());
            } else if (p instanceof LibroLiterario ll) {
                ps.setString(9, ll.getGeneroLiterario());
                ps.setString(10, ll.getIdiomaOriginal());
            } else if (p instanceof ArticuloAcademico aa) {
                ps.setInt(11, aa.getAnioPublicacion());
                ps.setString(12, aa.getIndexacion());
            }

            ps.setString(13, p.getCodigo());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la publicación en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM publicaciones WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la publicación en MySQL: " + e.getMessage(), e);
        }
    }

    // Reconstruye la subclase exacta a partir de la fila relacional
    private Publicacion mapearFila(ResultSet rs) throws SQLException, ValidacionNegocioException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_publicacion");
        String titulo = rs.getString("titulo");
        String autor = rs.getString("autor");
        int totalPaginas = rs.getInt("total_paginas");
        int paginaActual = rs.getInt("pagina_actual");
        String rutaArchivo = rs.getString("ruta_archivo");
        EstadoLectura estado = EstadoLectura.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case "TECNICO" -> new LibroTecnico(
                    codigo, titulo, autor, totalPaginas, paginaActual, rutaArchivo, estado,
                    rs.getString("area_tematica"), rs.getString("nivel_dificultad")
            );
            case "LITERARIO" -> new LibroLiterario(
                    codigo, titulo, autor, totalPaginas, paginaActual, rutaArchivo, estado,
                    rs.getString("genero_literario"), rs.getString("idioma_original")
            );
            case "ACADEMICO" -> new ArticuloAcademico(
                    codigo, titulo, autor, totalPaginas, paginaActual, rutaArchivo, estado,
                    rs.getInt("anio_publicacion"), rs.getString("indexacion")
            );
            default -> throw new SQLException("Tipo de publicación no reconocido en BD: " + tipo);
        };
    }
}