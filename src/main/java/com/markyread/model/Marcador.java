package com.markyread.model;

import com.markyread.exception.ValidacionNegocioException;
import java.time.LocalDate;

public class Marcador {
    private String idMarcador;
    private String codigoPublicacion;
    private int numeroPagina;
    private String tituloSeccion;
    private String citaDestacada;
    private String notaPersonal;
    private String etiqueta;
    private LocalDate fechaCreacion;

    public Marcador(String idMarcador, String codigoPublicacion, int numeroPagina,
                    String tituloSeccion, String citaDestacada, String notaPersonal,
                    String etiqueta, LocalDate fechaCreacion) throws ValidacionNegocioException {
        setIdMarcador(idMarcador);
        setCodigoPublicacion(codigoPublicacion);
        setNumeroPagina(numeroPagina);
        setTituloSeccion(tituloSeccion);
        setCitaDestacada(citaDestacada);
        setNotaPersonal(notaPersonal);
        setEtiqueta(etiqueta);
        this.fechaCreacion = (fechaCreacion != null) ? fechaCreacion : LocalDate.now();
    }

    public String aBloqueMarkdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("### [").append(etiqueta).append("] ").append(tituloSeccion)
                .append(" *(Pág. ").append(numeroPagina).append(")*\n");
        sb.append("> \"").append(citaDestacada).append("\"\n\n");
        if (notaPersonal != null && !notaPersonal.isBlank()) {
            sb.append("- **Nota personal:** ").append(notaPersonal).append("\n");
        }
        sb.append("- **ID:** `").append(idMarcador).append("` | **Fecha:** ").append(fechaCreacion).append("\n\n");
        return sb.toString();
    }

    public String getIdMarcador() { return idMarcador; }
    public void setIdMarcador(String idMarcador) throws ValidacionNegocioException {
        if (idMarcador == null || idMarcador.isBlank()) {
            throw new ValidacionNegocioException("El ID del marcador es obligatorio.");
        }
        this.idMarcador = idMarcador.trim();
    }

    public String getCodigoPublicacion() { return codigoPublicacion; }
    public void setCodigoPublicacion(String codigoPublicacion) throws ValidacionNegocioException {
        if (codigoPublicacion == null || codigoPublicacion.isBlank()) {
            throw new ValidacionNegocioException("El código de publicación asociado es obligatorio.");
        }
        this.codigoPublicacion = codigoPublicacion.trim();
    }

    public int getNumeroPagina() { return numeroPagina; }
    public void setNumeroPagina(int numeroPagina) throws ValidacionNegocioException {
        if (numeroPagina < 1) {
            throw new ValidacionNegocioException("El número de página del marcador debe ser mayor o igual a 1.");
        }
        this.numeroPagina = numeroPagina;
    }

    public String getTituloSeccion() { return tituloSeccion; }
    public void setTituloSeccion(String tituloSeccion) throws ValidacionNegocioException {
        if (tituloSeccion == null || tituloSeccion.trim().length() < 3 || tituloSeccion.trim().length() > 80) {
            throw new ValidacionNegocioException("El título de sección debe tener entre 3 y 80 caracteres.");
        }
        this.tituloSeccion = tituloSeccion.trim();
    }

    public String getCitaDestacada() { return citaDestacada; }
    public void setCitaDestacada(String citaDestacada) throws ValidacionNegocioException {
        if (citaDestacada == null || citaDestacada.trim().isEmpty() || citaDestacada.trim().length() > 500) {
            throw new ValidacionNegocioException("La cita destacada debe tener entre 1 y 500 caracteres.");
        }
        this.citaDestacada = citaDestacada.trim();
    }

    public String getNotaPersonal() { return notaPersonal; }
    public void setNotaPersonal(String notaPersonal) throws ValidacionNegocioException {
        if (notaPersonal != null && notaPersonal.length() > 300) {
            throw new ValidacionNegocioException("La nota personal no puede superar los 300 caracteres.");
        }
        this.notaPersonal = (notaPersonal == null) ? "" : notaPersonal.trim();
    }

    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) throws ValidacionNegocioException {
        if (etiqueta == null || etiqueta.isBlank()) {
            throw new ValidacionNegocioException("Debe seleccionar una etiqueta válida para el marcador.");
        }
        this.etiqueta = etiqueta.trim();
    }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}