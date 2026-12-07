package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;

import java.util.List;

public class ArticuloAcademico extends Publicacion {
    private static final List<String> INDEXACIONES_VALIDAS = List.of(
            "WoS", "Scopus", "SciELO", "Latindex", "Sin indexar"
    );

    private int anioPublicacion;
    private String indexacion;

    public ArticuloAcademico(String codigo, String titulo, String autor,
                             int totalPaginas, int paginaActual,
                             EstadoLectura estado, int anioPublicacion, String indexacion)
            throws ValidacionNegocioException {
        super(codigo, titulo, autor, totalPaginas, paginaActual, estado);
        setAnioPublicacion(anioPublicacion);
        setIndexacion(indexacion);
    }

    @Override
    public String getTipoNombre() {
        return "Artículo Académico";
    }

    @Override
    public double calcularTiempoRestanteMinutos() {
        double factorIndexacion = ("WoS".equalsIgnoreCase(indexacion) || "Scopus".equalsIgnoreCase(indexacion))
                ? 4.5
                : 3.5;
        return getPaginasRestantes() * factorIndexacion;
    }

    @Override
    protected String generarMetadatosEspecificosMd() {
        return "- **Año de Publicación:** " + anioPublicacion + "\n"
                + "- **Indexación:** " + indexacion + "\n";
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) throws ValidacionNegocioException {
        if (anioPublicacion < 1950 || anioPublicacion > 2026) {
            throw new ValidacionNegocioException("El año de publicación debe estar entre 1950 y 2026.");
        }
        this.anioPublicacion = anioPublicacion;
    }

    public String getIndexacion() {
        return indexacion;
    }

    public void setIndexacion(String indexacion) throws ValidacionNegocioException {
        if (indexacion == null || !INDEXACIONES_VALIDAS.contains(indexacion.trim())) {
            throw new ValidacionNegocioException("Selecciona una indexación válida para el Artículo Académico.");
        }
        this.indexacion = indexacion.trim();
    }
}