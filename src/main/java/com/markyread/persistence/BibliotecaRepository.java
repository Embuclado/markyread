package com.markyread.persistence;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ReglaNegocioException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class BibliotecaRepository {
    public static final int MAX_LIBROS_TECNICOS = 25;
    public static final int MAX_LIBROS_LITERARIOS = 40;
    public static final int MAX_ARTICULOS_ACADEMICOS = 60;

    private final PublicacionDAO publicacionDAO;
    private final MarcadorDAO marcadorDAO;

    public BibliotecaRepository(PublicacionDAO publicacionDAO, MarcadorDAO marcadorDAO) {
        this.publicacionDAO = publicacionDAO;
        this.marcadorDAO = marcadorDAO;
    }

    public List<Publicacion> obtenerCatalogoCompleto() throws PersistenciaException {
        List<Publicacion> publicaciones = publicacionDAO.listarTodas();
        for (Publicacion p : publicaciones) {
            p.reemplazarMarcadores(marcadorDAO.listarPorPublicacion(p.getCodigo()));
        }
        return publicaciones;
    }

    // Genera automáticamente el siguiente código correlativo según el tipo (C5)
    public String generarSiguienteCodigo(String tipoNombre) throws PersistenciaException {
        String prefijo = switch (tipoNombre) {
            case "Libro Técnico" -> "PUB-TEC-";
            case "Libro Literario" -> "PUB-LIT-";
            default -> "PUB-ART-";
        };

        int maxCorrelativo = 0;
        for (Publicacion p : publicacionDAO.listarTodas()) {
            if (p.getCodigo().startsWith(prefijo)) {
                try {
                    int num = Integer.parseInt(p.getCodigo().substring(prefijo.length()));
                    if (num > maxCorrelativo) {
                        maxCorrelativo = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s%04d", prefijo, maxCorrelativo + 1);
    }

    public void registrarPublicacion(Publicacion nueva)
            throws PersistenciaException, ReglaNegocioException {
        if (publicacionDAO.buscarPorCodigo(nueva.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un texto registrado con el código " + nueva.getCodigo() + ".");
        }

        List<Publicacion> actuales = publicacionDAO.listarTodas();
        validarCapacidadPorTipo(nueva, actuales);

        if (!publicacionDAO.insertar(nueva)) {
            throw new ReglaNegocioException("No se pudo guardar el texto en la base de datos.");
        }
    }

    // Regla R3: Capacidad máxima por subtipo sin contar los que están en estado ARCHIVADA
    private void validarCapacidadPorTipo(Publicacion nueva, List<Publicacion> existentes)
            throws ReglaNegocioException {
        if (nueva instanceof LibroTecnico) {
            long activos = existentes.stream()
                    .filter(p -> p instanceof LibroTecnico && p.getEstado() != EstadoLectura.ARCHIVADA)
                    .count();
            if (activos >= MAX_LIBROS_TECNICOS) {
                throw new ReglaNegocioException("Capacidad R3 alcanzada: máximo " + MAX_LIBROS_TECNICOS + " Libros Técnicos activos.");
            }
        } else if (nueva instanceof LibroLiterario) {
            long activos = existentes.stream()
                    .filter(p -> p instanceof LibroLiterario && p.getEstado() != EstadoLectura.ARCHIVADA)
                    .count();
            if (activos >= MAX_LIBROS_LITERARIOS) {
                throw new ReglaNegocioException("Capacidad R3 alcanzada: máximo " + MAX_LIBROS_LITERARIOS + " Libros Literarios activos.");
            }
        } else if (nueva instanceof ArticuloAcademico) {
            long activos = existentes.stream()
                    .filter(p -> p instanceof ArticuloAcademico && p.getEstado() != EstadoLectura.ARCHIVADA)
                    .count();
            if (activos >= MAX_ARTICULOS_ACADEMICOS) {
                throw new ReglaNegocioException("Capacidad R3 alcanzada: máximo " + MAX_ARTICULOS_ACADEMICOS + " Artículos Académicos activos.");
            }
        }
    }

    public void actualizarPublicacion(Publicacion pub) throws PersistenciaException, ReglaNegocioException {
        if (!publicacionDAO.actualizar(pub)) {
            throw new ReglaNegocioException("No se encontró el texto " + pub.getCodigo() + " para actualizar.");
        }
    }

    public void actualizarAvanceLectura(Publicacion pub, int nuevaPagina)
            throws ValidacionNegocioException, ReglaNegocioException, PersistenciaException {
        pub.registrarAvance(nuevaPagina);
        actualizarPublicacion(pub);
    }

    public void cambiarEstadoManual(Publicacion pub, EstadoLectura nuevoEstado)
            throws ReglaNegocioException, PersistenciaException {
        if (pub.getEstado() == EstadoLectura.ARCHIVADA && nuevoEstado != EstadoLectura.ARCHIVADA) {
            throw new ReglaNegocioException("Un texto ARCHIVADO está bloqueado y no puede volver a un estado previo.");
        }
        pub.setEstado(nuevoEstado);
        actualizarPublicacion(pub);
    }

    public void eliminarPublicacion(String codigo) throws PersistenciaException, ReglaNegocioException {
        if (!publicacionDAO.eliminar(codigo)) {
            throw new ReglaNegocioException("No se pudo eliminar el texto " + codigo + ".");
        }
    }

    public Marcador crearMarcadorEnPublicacion(Publicacion pub, int numeroPagina, String tituloSeccion,
                                               String citaDestacada, String notaPersonal, String etiqueta)
            throws ValidacionNegocioException, ReglaNegocioException, PersistenciaException {
        pub.reemplazarMarcadores(marcadorDAO.listarPorPublicacion(pub.getCodigo()));

        String idGenerado = String.format("MK-%04d-%03d",
                marcadorDAO.contarTodos() + 1,
                (int) (System.currentTimeMillis() % 1000));

        Marcador nuevo = pub.agregarMarcador(idGenerado, numeroPagina, tituloSeccion, citaDestacada, notaPersonal, etiqueta);

        if (!marcadorDAO.insertar(nuevo)) {
            throw new ReglaNegocioException("No se pudo guardar el highlight en la base de datos.");
        }
        return nuevo;
    }

    public void eliminarMarcador(Publicacion pub, String idMarcador)
            throws PersistenciaException, ReglaNegocioException {
        if (pub.getEstado() == EstadoLectura.ARCHIVADA) {
            throw new ReglaNegocioException("No se pueden eliminar highlights de un texto ARCHIVADO.");
        }
        if (!marcadorDAO.eliminar(idMarcador)) {
            throw new ReglaNegocioException("No se encontró el highlight " + idMarcador + ".");
        }
        pub.reemplazarMarcadores(marcadorDAO.listarPorPublicacion(pub.getCodigo()));
    }

    public Path exportarMarcadoresYArchivar(Publicacion pub, Path carpetaDestino, boolean archivarAlExportar)
            throws PersistenciaException, ReglaNegocioException, IOException {
        pub.reemplazarMarcadores(marcadorDAO.listarPorPublicacion(pub.getCodigo()));
        Path generado = pub.exportarAMarkdown(carpetaDestino);
        if (archivarAlExportar && pub.getEstado() != EstadoLectura.ARCHIVADA) {
            pub.setEstado(EstadoLectura.ARCHIVADA);
            actualizarPublicacion(pub);
        }
        return generado;
    }

    public double calcularTiempoTotalPendienteCatalogo() throws PersistenciaException {
        List<Publicacion> todas = publicacionDAO.listarTodas();
        double totalMinutos = 0.0;
        for (Publicacion p : todas) {
            if (p.getEstado() != EstadoLectura.FINALIZADA && p.getEstado() != EstadoLectura.ARCHIVADA) {
                totalMinutos += p.calcularTiempoRestanteMinutos();
            }
        }
        return totalMinutos;
    }
}