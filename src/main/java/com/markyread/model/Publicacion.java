package com.markyread.model;

import com.markyread.exception.ReglaNegocioException;
import com.markyread.exception.ValidacionNegocioException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public abstract class Publicacion implements ExportableMarkdown {
    private static final Pattern PATRON_CODIGO = Pattern.compile("^PUB-(TEC|LIT|ART)-\\d{4}$");
    public static final int MAX_MARCADORES_POR_OBRA = 30;
    public static final int MAX_MARCADORES_POR_PAGINA = 3;

    private String codigo;
    private String titulo;
    private String autor;
    private int totalPaginas;
    private int paginaActual;
    private String rutaArchivo;
    private EstadoLectura estado;
    private final List<Marcador> marcadores;

    protected Publicacion(String codigo, String titulo, String autor, int totalPaginas,
                          int paginaActual, String rutaArchivo, EstadoLectura estado)
            throws ValidacionNegocioException {
        setCodigo(codigo);
        setTitulo(titulo);
        setAutor(autor);
        setTotalPaginas(totalPaginas);
        setPaginaActual(paginaActual);
        setRutaArchivo(rutaArchivo);
        this.estado = (estado != null) ? estado : EstadoLectura.PENDIENTE;
        this.marcadores = new ArrayList<>();
    }

    // metodos abstract que hacen que obligadamente cada subclase especialize su comportamiento
    public abstract String getTipoNombre();
    public abstract double calcularTiempoRestanteMinutos();
    protected abstract String generarMetadatosEspecificosMd();

    public int getPaginasRestantes() {
        return Math.max(0, totalPaginas - paginaActual);
    }

    public double getPorcentajeAvance() {
        if (totalPaginas == 0) return 0.0;
        return Math.round((paginaActual * 1000.0) / totalPaginas) / 10.0;
    }

    //  actualiza página y transiciona estado ordenado
    public void registrarAvance(int nuevaPagina) throws ValidacionNegocioException, ReglaNegocioException {
        if (this.estado == EstadoLectura.ARCHIVADA) {
            throw new ReglaNegocioException("La publicación está ARCHIVADA y se encuentra en modo solo lectura.");
        }
        if (nuevaPagina < 0 || nuevaPagina > totalPaginas) {
            throw new ValidacionNegocioException("La página debe estar entre 0 y " + totalPaginas + ".");
        }
        this.paginaActual = nuevaPagina;
        if (nuevaPagina == 0) {
            this.estado = EstadoLectura.PENDIENTE;
        } else if (nuevaPagina < totalPaginas) {
            this.estado = EstadoLectura.EN_LECTURA;
        } else {
            this.estado = EstadoLectura.FINALIZADA;
        }
    }

    // agrega un objeto Marcador ya instanciado validando
    public void agregarMarcador(Marcador marcador) throws ValidacionNegocioException, ReglaNegocioException {
        if (this.estado == EstadoLectura.ARCHIVADA) {
            throw new ReglaNegocioException("No se pueden añadir marcadores a una publicación ARCHIVADA.");
        }
        if (marcador.getNumeroPagina() > this.totalPaginas) {
            throw new ValidacionNegocioException(
                    "La página del marcador (" + marcador.getNumeroPagina() +
                            ") supera el total de páginas de la obra (" + this.totalPaginas + ")."
            );
        }
        if (this.marcadores.size() >= MAX_MARCADORES_POR_OBRA) {
            throw new ReglaNegocioException(
                    "Límite R2 alcanzado: la publicación ya tiene " + MAX_MARCADORES_POR_OBRA + " marcadores."
            );
        }

        int enMismaPagina = 0;
        for (Marcador m : this.marcadores) {
            if (m.getNumeroPagina() == marcador.getNumeroPagina()) {
                enMismaPagina++;
            }
        }
        if (enMismaPagina >= MAX_MARCADORES_POR_PAGINA) {
            throw new ReglaNegocioException(
                    "Límite R2 alcanzado: máximo " + MAX_MARCADORES_POR_PAGINA +
                            " marcadores en la página " + marcador.getNumeroPagina() + "."
            );
        }
        this.marcadores.add(marcador);
    }

    //  construye y agrega el Marcador desde datos directos
    public Marcador agregarMarcador(String idMarcador, int numeroPagina, String tituloSeccion,
                                    String citaDestacada, String notaPersonal, String etiqueta)
            throws ValidacionNegocioException, ReglaNegocioException {
        Marcador nuevo = new Marcador(
                idMarcador, this.codigo, numeroPagina, tituloSeccion,
                citaDestacada, notaPersonal, etiqueta, LocalDate.now()
        );
        agregarMarcador(nuevo);
        return nuevo;
    }

    public void reemplazarMarcadores(List<Marcador> listaCargada) {
        this.marcadores.clear();
        if (listaCargada != null) {
            this.marcadores.addAll(listaCargada);
        }
    }

    @Override
    public String generarContenidoMarkdown() {
        StringBuilder md = new StringBuilder();
        md.append("# ").append(titulo).append("\n\n");
        md.append("- **Código:** `").append(codigo).append("`\n");
        md.append("- **Tipo:** ").append(getTipoNombre()).append("\n");
        md.append("- **Autor:** ").append(autor).append("\n");
        md.append("- **Estado:** ").append(estado.name()).append("\n");
        md.append("- **Progreso:** ").append(paginaActual).append(" / ").append(totalPaginas)
                .append(" páginas (").append(getPorcentajeAvance()).append("%)\n");
        md.append("- **Tiempo estimado restante:** ")
                .append(String.format("%.1f", calcularTiempoRestanteMinutos())).append(" min\n");
        md.append(generarMetadatosEspecificosMd());
        md.append("\n---\n\n## Marcadores y Citas (").append(marcadores.size()).append(")\n\n");

        if (marcadores.isEmpty()) {
            md.append("*No hay marcadores registrados para esta publicación.*\n");
        } else {
            for (Marcador m : marcadores) {
                md.append(m.aBloqueMarkdown());
            }
        }
        return md.toString();
    }

    @Override
    public Path exportarAMarkdown(Path directorioDestino) throws IOException {
        Files.createDirectories(directorioDestino);
        Path archivoSalida = directorioDestino.resolve(codigo + "_marcadores.md");
        Files.writeString(archivoSalida, generarContenidoMarkdown(), StandardCharsets.UTF_8);
        return archivoSalida;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) throws ValidacionNegocioException {
        if (codigo == null || !PATRON_CODIGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionNegocioException("El código debe cumplir el formato PUB-(TEC|LIT|ART)-0000.");
        }
        this.codigo = codigo.trim();
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) throws ValidacionNegocioException {
        if (titulo == null || titulo.trim().length() < 3 || titulo.trim().length() > 120) {
            throw new ValidacionNegocioException("El título debe tener entre 3 y 120 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public String getAutor() { return autor; }
    public void setAutor(String autor) throws ValidacionNegocioException {
        if (autor == null || autor.trim().length() < 3 || autor.trim().length() > 80) {
            throw new ValidacionNegocioException("El autor debe tener entre 3 y 80 caracteres.");
        }
        this.autor = autor.trim();
    }

    public int getTotalPaginas() { return totalPaginas; }
    public void setTotalPaginas(int totalPaginas) throws ValidacionNegocioException {
        if (totalPaginas < 1 || totalPaginas > 5000) {
            throw new ValidacionNegocioException("El total de páginas debe estar entre 1 y 5000.");
        }
        this.totalPaginas = totalPaginas;
    }

    public int getPaginaActual() { return paginaActual; }
    public void setPaginaActual(int paginaActual) throws ValidacionNegocioException {
        if (paginaActual < 0 || paginaActual > this.totalPaginas) {
            throw new ValidacionNegocioException("La página actual debe estar entre 0 y " + this.totalPaginas + ".");
        }
        this.paginaActual = paginaActual;
    }

    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) throws ValidacionNegocioException {
        if (rutaArchivo == null || rutaArchivo.isBlank()) {
            throw new ValidacionNegocioException("La ruta del archivo es obligatoria.");
        }
        String lower = rutaArchivo.trim().toLowerCase();
        if (!lower.endsWith(".txt") && !lower.endsWith(".md") && !lower.endsWith(".pdf")) {
            throw new ValidacionNegocioException("El archivo debe terminar en .txt, .md o .pdf.");
        }
        this.rutaArchivo = rutaArchivo.trim();
    }

    public EstadoLectura getEstado() { return estado; }
    public void setEstado(EstadoLectura estado) {
        if (estado != null) this.estado = estado;
    }

    public List<Marcador> getMarcadores() {
        return Collections.unmodifiableList(marcadores);
    }

    public String getTiempoEstimadoTexto() {
        return String.format("%.1f min", calcularTiempoRestanteMinutos());
    }
}