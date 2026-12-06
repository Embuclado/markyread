package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;

public class LibroTecnico extends Publicacion {
    private String areaTematica;
    private String nivelDificultad;

    public LibroTecnico(String codigo, String titulo, String autor, int totalPaginas,
                        int paginaActual, String rutaArchivo, EstadoLectura estado,
                        String areaTematica, String nivelDificultad) throws ValidacionNegocioException {
        super(codigo, titulo, autor, totalPaginas, paginaActual, rutaArchivo, estado);
        setAreaTematica(areaTematica);
        setNivelDificultad(nivelDificultad);
    }

    @Override
    public String getTipoNombre() {
        return "Libro Técnico";
    }

    @Override
    public double calcularTiempoRestanteMinutos() {
        double factorDificultad = switch (nivelDificultad) {
            case "Intermedio" -> 1.3;
            case "Avanzado" -> 1.6;
            default -> 1.0; // basico
        };
        return getPaginasRestantes() * 3.0 * factorDificultad;
    }

    @Override
    protected String generarMetadatosEspecificosMd() {
        return "- **Área temática:** " + areaTematica + "\n" +
                "- **Nivel de dificultad:** " + nivelDificultad + "\n";
    }

    public String getAreaTematica() { return areaTematica; }
    public void setAreaTematica(String areaTematica) throws ValidacionNegocioException {
        if (areaTematica == null || areaTematica.isBlank()) {
            throw new ValidacionNegocioException("El área temática es obligatoria para un Libro Técnico.");
        }
        this.areaTematica = areaTematica.trim();
    }

    public String getNivelDificultad() { return nivelDificultad; }
    public void setNivelDificultad(String nivelDificultad) throws ValidacionNegocioException {
        if (nivelDificultad == null || nivelDificultad.isBlank()) {
            throw new ValidacionNegocioException("El nivel de dificultad es obligatorio para un Libro Técnico.");
        }
        this.nivelDificultad = nivelDificultad.trim();
    }
}