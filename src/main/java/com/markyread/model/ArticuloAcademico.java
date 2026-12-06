package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;

public class ArticuloAcademico extends Publicacion {
    private int anioPublicacion;
    private String indexacion;

    public ArticuloAcademico(String codigo, String titulo, String autor, int totalPaginas,
                             int paginaActual, String rutaArchivo, EstadoLectura estado,
                             int anioPublicacion, String indexacion) throws ValidacionNegocioException {
        super(codigo, titulo, autor, totalPaginas, paginaActual, rutaArchivo, estado);
        setAnioPublicacion(anioPublicacion);
        setIndexacion(indexacion);
    }

    @Override
    public String getTipoNombre() {
        return "Artículo Académico";
    }

    @Override
    public double calcularTiempoRestanteMinutos() {
        double recargoIndexacion = switch (indexacion) {
            case "WoS", "Scopus" -> 15.0;
            case "SciELO", "Latindex" -> 10.0;
            default -> 0.0; // Sin indexar
        };
        return (getPaginasRestantes() * 4.0) + recargoIndexacion;
    }

    @Override
    protected String generarMetadatosEspecificosMd() {
        return "- **Año de publicación:** " + anioPublicacion + "\n" +
                "- **Indexación:** " + indexacion + "\n";
    }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) throws ValidacionNegocioException {
        if (anioPublicacion < 1950 || anioPublicacion > 2026) {
            throw new ValidacionNegocioException("El año de publicación debe estar entre 1950 y 2026.");
        }
        this.anioPublicacion = anioPublicacion;
    }

    public String getIndexacion() { return indexacion; }
    public void setIndexacion(String indexacion) throws ValidacionNegocioException {
        if (indexacion == null || indexacion.isBlank()) {
            throw new ValidacionNegocioException("La indexación es obligatoria para un Artículo Académico.");
        }
        this.indexacion = indexacion.trim();
    }
}