package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;

import java.util.List;

public class LibroTecnico extends Publicacion {
    private static final List<String> AREAS_VALIDAS = List.of(
            "Programación", "Ciencias", "Matemáticas", "Ingeniería", "Diseño"
    );
    private static final List<String> NIVELES_VALIDOS = List.of(
            "Básico", "Intermedio", "Avanzado"
    );

    private String areaTematica;
    private String nivelDificultad;

    public LibroTecnico(String codigo, String titulo, String autor,
                        int totalPaginas, int paginaActual,
                        EstadoLectura estado, String areaTematica, String nivelDificultad)
            throws ValidacionNegocioException {
        super(codigo, titulo, autor, totalPaginas, paginaActual, estado);
        setAreaTematica(areaTematica);
        setNivelDificultad(nivelDificultad);
    }

    @Override
    public String getTipoNombre() {
        return "Libro Técnico";
    }

    @Override
    public double calcularTiempoRestanteMinutos() {
        double minutosPorPagina = switch (nivelDificultad) {
            case "Básico" -> 2.5;
            case "Avanzado" -> 4.5;
            default -> 3.5; // Intermedio
        };
        return getPaginasRestantes() * minutosPorPagina;
    }

    @Override
    protected String generarMetadatosEspecificosMd() {
        return "- **Área Temática:** " + areaTematica + "\n"
                + "- **Nivel de Dificultad:** " + nivelDificultad + "\n";
    }

    public String getAreaTematica() {
        return areaTematica;
    }

    public void setAreaTematica(String areaTematica) throws ValidacionNegocioException {
        if (areaTematica == null || !AREAS_VALIDAS.contains(areaTematica.trim())) {
            throw new ValidacionNegocioException("Selecciona un área temática válida para el Libro Técnico.");
        }
        this.areaTematica = areaTematica.trim();
    }

    public String getNivelDificultad() {
        return nivelDificultad;
    }

    public void setNivelDificultad(String nivelDificultad) throws ValidacionNegocioException {
        if (nivelDificultad == null || !NIVELES_VALIDOS.contains(nivelDificultad.trim())) {
            throw new ValidacionNegocioException("Selecciona un nivel de dificultad válido (Básico, Intermedio o Avanzado).");
        }
        this.nivelDificultad = nivelDificultad.trim();
    }
}