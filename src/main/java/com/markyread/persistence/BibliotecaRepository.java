package com.markyread.persistence;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ReglaNegocioException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class BibliotecaRepository {
    // capacidad máxima por cada subtipo en el catálogo
    public static final int MAX_LIBROS_TECNICOS = 25;
    public static final int MAX_LIBROS_LITERARIOS = 40;
    public static final int MAX_ARTICULOS_ACADEMICOS = 60;

    //ase opera exclusivamente contra las interfaces DAO xd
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

    public void registrarPublicacion(Publicacion nueva)
            throws PersistenciaException, ReglaNegocioException {
        if (publicacionDAO.buscarPorCodigo(nueva.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe una publicación registrada con el código " + nueva.getCodigo() + ".");
        }

        List<Publicacion> actuales = publicacionDAO.listarTodas();
        validarCapacidadPorTipo(nueva, actuales);

        if (!publicacionDAO.insertar(nueva)) {
            throw new ReglaNegocioException("No se pudo guardar la publicación en la base de datos.");
        }
    }

    private void validarCapacidadPorTipo(Publicacion nueva, List<Publicacion> existentes)
            throws ReglaNegocioException {
        if (nueva instanceof LibroTecnico) {
            long totalTecnicos = existentes.stream().filter(p -> p instanceof LibroTecnico).count();
            if (totalTecnicos >= MAX_LIBROS_TECNICOS) {
                throw new ReglaNegocioException("Capacidad R3 alcanzada: máximo " + MAX_LIBROS_TECNICOS + " Libros Técnicos.");
            }
        } else if (nueva instanceof LibroLiterario) {
            long totalLiterarios = existentes.stream().filter(p -> p instanceof LibroLiterario).count();
            if (totalLiterarios >= MAX_LIBROS_LITERARIOS) {
                throw new ReglaNegocioException("Capacidad R3 alcanzada: máximo " + MAX_LIBROS_LITERARIOS + " Libros Literarios.");
            }
        } else if (nueva instanceof ArticuloAcademico) {
            long totalArticulos = existentes.stream().filter(p -> p instanceof ArticuloAcademico).count();
            if (totalArticulos >= MAX_ARTICULOS_ACADEMICOS) {
                throw new ReglaNegocioException("Capacidad R3 alcanzada: máximo " + MAX_ARTICULOS_ACADEMICOS + " Artículos Académicos.");
            }
        }
    }

    public void actualizarPublicacion(Publicacion pub) throws PersistenciaException, ReglaNegocioException {
        if (!publicacionDAO.actualizar(pub)) {
            throw new ReglaNegocioException("No se encontró la publicación " + pub.getCodigo() + " para actualizar.");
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
            throw new ReglaNegocioException("Una publicación ARCHIVADA está bloqueada y no puede volver a un estado previo.");
        }
        pub.setEstado(nuevoEstado);
        actualizarPublicacion(pub);
    }

    public void eliminarPublicacion(String codigo) throws PersistenciaException, ReglaNegocioException {
        if (!publicacionDAO.eliminar(codigo)) {
            throw new ReglaNegocioException("No se pudo eliminar la publicación " + codigo + ".");
        }
    }

    public Marcador crearMarcadorEnPublicacion(Publicacion pub, int numeroPagina, String tituloSeccion,
                                               String citaDestacada, String notaPersonal, String etiqueta)
            throws ValidacionNegocioException, ReglaNegocioException, PersistenciaException {
        //sincroniza los marcadores reales desde MySQL antes de validar Regla de negocio 2
        pub.reemplazarMarcadores(marcadorDAO.listarPorPublicacion(pub.getCodigo()));

        String idGenerado = String.format("MK-%04d-%03d",
                marcadorDAO.contarTodos() + 1,
                (int) (System.currentTimeMillis() % 1000));

        Marcador nuevo = pub.agregarMarcador(idGenerado, numeroPagina, tituloSeccion, citaDestacada, notaPersonal, etiqueta);

        if (!marcadorDAO.insertar(nuevo)) {
            throw new ReglaNegocioException("No se pudo guardar el marcador en la base de datos.");
        }
        return nuevo;
    }

    public void eliminarMarcador(Publicacion pub, String idMarcador)
            throws PersistenciaException, ReglaNegocioException {
        if (pub.getEstado() == EstadoLectura.ARCHIVADA) {
            throw new ReglaNegocioException("No se pueden eliminar marcadores de una publicación ARCHIVADA.");
        }
        if (!marcadorDAO.eliminar(idMarcador)) {
            throw new ReglaNegocioException("No se encontró el marcador " + idMarcador + ".");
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
        // polimorfismo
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