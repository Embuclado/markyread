package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;

import java.util.List;

public class LibroLiterario extends Publicacion {
    private static final List<String> GENEROS_VALIDOS = List.of(
            "Novela", "Cuento", "Ensayo", "Ciencia Ficción", "Historia"
    );
    private static final List<String> IDIOMAS_VALIDOS = List.of(
            "Español", "Inglés", "Francés", "Portugués", "Alemán"
    );

    private String generoLiterario;
    private String idiomaOriginal;

    public LibroLiterario(String codigo, String titulo, String autor,
                          int totalPaginas, int paginaActual,
                          EstadoLectura estado, String generoLiterario, String idiomaOriginal)
            throws ValidacionNegocioException {
        super(codigo, titulo, autor, totalPaginas, paginaActual, estado);
        setGeneroLiterario(generoLiterario);
        setIdiomaOriginal(idiomaOriginal);
    }

    @Override
    public String getTipoNombre() {
        return "Libro Literario";
    }

    @Override
    public double calcularTiempoRestanteMinutos() {
        double minutosPorPagina = "Español".equalsIgnoreCase(idiomaOriginal) ? 1.5 : 2.0;
        return getPaginasRestantes() * minutosPorPagina;
    }

    @Override
    protected String generarMetadatosEspecificosMd() {
        return "- **Género Literario:** " + generoLiterario + "\n"
                + "- **Idioma Original:** " + idiomaOriginal + "\n";
    }

    public String getGeneroLiterario() {
        return generoLiterario;
    }

    public void setGeneroLiterario(String generoLiterario) throws ValidacionNegocioException {
        if (generoLiterario == null || !GENEROS_VALIDOS.contains(generoLiterario.trim())) {
            throw new ValidacionNegocioException("Selecciona un género literario válido.");
        }
        this.generoLiterario = generoLiterario.trim();
    }

    public String getIdiomaOriginal() {
        return idiomaOriginal;
    }

    public void setIdiomaOriginal(String idiomaOriginal) throws ValidacionNegocioException {
        if (idiomaOriginal == null || !IDIOMAS_VALIDOS.contains(idiomaOriginal.trim())) {
            throw new ValidacionNegocioException("Selecciona un idioma original válido.");
        }
        this.idiomaOriginal = idiomaOriginal.trim();
    }
}