package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;

public class LibroLiterario extends Publicacion {
    private String generoLiterario;
    private String idiomaOriginal;

    public LibroLiterario(String codigo, String titulo, String autor, int totalPaginas,
                          int paginaActual, String rutaArchivo, EstadoLectura estado,
                          String generoLiterario, String idiomaOriginal) throws ValidacionNegocioException {
        super(codigo, titulo, autor, totalPaginas, paginaActual, rutaArchivo, estado);
        setGeneroLiterario(generoLiterario);
        setIdiomaOriginal(idiomaOriginal);
    }

    @Override
    public String getTipoNombre() {
        return "Libro Literario";
    }

    @Override
    public double calcularTiempoRestanteMinutos() {
        double factorIdioma = "Español".equalsIgnoreCase(idiomaOriginal) ? 1.0 : 1.25;
        return getPaginasRestantes() * 1.5 * factorIdioma;
    }

    @Override
    protected String generarMetadatosEspecificosMd() {
        return "- **Género literario:** " + generoLiterario + "\n" +
                "- **Idioma original:** " + idiomaOriginal + "\n";
    }

    public String getGeneroLiterario() { return generoLiterario; }
    public void setGeneroLiterario(String generoLiterario) throws ValidacionNegocioException {
        if (generoLiterario == null || generoLiterario.isBlank()) {
            throw new ValidacionNegocioException("El género literario es obligatorio para un Libro Literario.");
        }
        this.generoLiterario = generoLiterario.trim();
    }

    public String getIdiomaOriginal() { return idiomaOriginal; }
    public void setIdiomaOriginal(String idiomaOriginal) throws ValidacionNegocioException {
        if (idiomaOriginal == null || idiomaOriginal.isBlank()) {
            throw new ValidacionNegocioException("El idioma original es obligatorio para un Libro Literario.");
        }
        this.idiomaOriginal = idiomaOriginal.trim();
    }
}