package com.markyread.controller;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ReglaNegocioException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.*;
import com.markyread.persistence.BibliotecaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class PrincipalController {

    @FXML private Label lblResumenCatalogo;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;

    @FXML private TableView<Publicacion> tablaPublicaciones;
    @FXML private TableColumn<Publicacion, String> colCodigo;
    @FXML private TableColumn<Publicacion, String> colTipo;
    @FXML private TableColumn<Publicacion, String> colTitulo;
    @FXML private TableColumn<Publicacion, String> colAutor;
    @FXML private TableColumn<Publicacion, String> colProgreso;
    @FXML private TableColumn<Publicacion, String> colHighlights;
    @FXML private TableColumn<Publicacion, String> colEstado;
    @FXML private TableColumn<Publicacion, String> colTiempoRestante;

    @FXML private TextField txtNuevaPagina;
    @FXML private ComboBox<EstadoLectura> cmbEstadoManual;

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<String> cmbTipoPublicacion;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtTotalPaginas;
    @FXML private TextField txtPaginaActual;

    @FXML private Label lblCampoEspecifico1;
    @FXML private ComboBox<String> cmbEspecifico1;
    @FXML private Label lblCampoEspecifico2;
    @FXML private ComboBox<String> cmbEspecifico2;
    @FXML private TextField txtAnioPublicacion;

    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;

    private BibliotecaRepository repository;
    private final ObservableList<Publicacion> listaObservable = FXCollections.observableArrayList();
    private FilteredList<Publicacion> listaFiltrada;
    private boolean modoEdicion = false;

    public void setRepository(BibliotecaRepository repository) {
        this.repository = repository;
        cargarDatosDesdeBD();
        generarCodigoAutomatico();
    }

    @FXML
    public void initialize() {
        configurarColumnasTabla();
        configurarEstiloFilasPorEstado();
        configurarCombos();
        configurarFiltradoEnTiempoReal();
        configurarSeleccionTabla();
        handleCambioTipoFormulario();
        actualizarModoFormulario(false, null);
    }

    private void configurarColumnasTabla() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoNombre()));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colProgreso.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getPaginaActual() + "/" + cell.getValue().getTotalPaginas()
        ));
        colHighlights.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getMarcadores().size() + "/30"
        ));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().name()));
        colTiempoRestante.setCellValueFactory(new PropertyValueFactory<>("tiempoEstimadoTexto"));
    }

    private void configurarEstiloFilasPorEstado() {
        tablaPublicaciones.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Publicacion item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "estado-pendiente", "estado-en-lectura", "estado-pausada",
                        "estado-finalizada", "estado-archivada"
                );
                if (!empty && item != null) {
                    String claseEstado = switch (item.getEstado()) {
                        case PENDIENTE -> "estado-pendiente";
                        case EN_LECTURA -> "estado-en-lectura";
                        case PAUSADA -> "estado-pausada";
                        case FINALIZADA -> "estado-finalizada";
                        case ARCHIVADA -> "estado-archivada";
                    };
                    getStyleClass().add(claseEstado);
                }
            }
        });
    }

    private void configurarCombos() {
        cmbTipoPublicacion.setItems(FXCollections.observableArrayList(
                "Libro Técnico", "Libro Literario", "Artículo Académico"
        ));
        cmbTipoPublicacion.getSelectionModel().selectFirst();

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos los tipos", "Libro Técnico", "Libro Literario", "Artículo Académico"
        ));
        cmbFiltroTipo.getSelectionModel().selectFirst();

        ObservableList<String> estadosFiltro = FXCollections.observableArrayList("Todos los estados");
        for (EstadoLectura est : EstadoLectura.values()) {
            estadosFiltro.add(est.name());
        }
        cmbFiltroEstado.setItems(estadosFiltro);
        cmbFiltroEstado.getSelectionModel().selectFirst();

        cmbEstadoManual.setItems(FXCollections.observableArrayList(EstadoLectura.values()));
        cmbEstadoManual.getSelectionModel().selectFirst();
    }

    private void configurarFiltradoEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaObservable, p -> true);

        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());

        SortedList<Publicacion> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaPublicaciones.comparatorProperty());
        tablaPublicaciones.setItems(listaOrdenada);
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoFiltro = cmbFiltroTipo.getValue();
        String estadoFiltro = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(pub -> {
            boolean coincideTipo = (tipoFiltro == null || "Todos los tipos".equals(tipoFiltro))
                    || pub.getTipoNombre().equals(tipoFiltro);

            boolean coincideEstado = (estadoFiltro == null || "Todos los estados".equals(estadoFiltro))
                    || pub.getEstado().name().equals(estadoFiltro);

            boolean coincideTexto = texto.isEmpty()
                    || pub.getCodigo().toLowerCase().contains(texto)
                    || pub.getTitulo().toLowerCase().contains(texto)
                    || pub.getAutor().toLowerCase().contains(texto)
                    || coincideConAlgunHighlight(pub, texto);

            return coincideTipo && coincideEstado && coincideTexto;
        });
    }

    private boolean coincideConAlgunHighlight(Publicacion pub, String texto) {
        for (Marcador m : pub.getMarcadores()) {
            if (m.getEtiqueta().toLowerCase().contains(texto)
                    || m.getTituloSeccion().toLowerCase().contains(texto)
                    || m.getCitaDestacada().toLowerCase().contains(texto)) {
                return true;
            }
        }
        return false;
    }

    @FXML
    public void handleLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.getSelectionModel().selectFirst();
        cmbFiltroEstado.getSelectionModel().selectFirst();
    }

    private void configurarSeleccionTabla() {
        tablaPublicaciones.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                cargarEnFormulario(sel);
            }
        });
    }

    private void actualizarModoFormulario(boolean enEdicion, String codigoTexto) {
        this.modoEdicion = enEdicion;
        if (enEdicion) {
            lblTituloFormulario.setText("Editando Texto: " + codigoTexto);
            cmbTipoPublicacion.setDisable(true);
            btnGuardar.setDisable(true);
            btnActualizar.setDisable(false);
            btnEliminar.setDisable(false);
        } else {
            lblTituloFormulario.setText("Nuevo Texto");
            cmbTipoPublicacion.setDisable(false);
            btnGuardar.setDisable(false);
            btnActualizar.setDisable(true);
            btnEliminar.setDisable(true);
            generarCodigoAutomatico();
        }
    }

    private void generarCodigoAutomatico() {
        if (repository == null || modoEdicion) return;
        try {
            String tipoActual = (cmbTipoPublicacion.getValue() != null)
                    ? cmbTipoPublicacion.getValue()
                    : "Libro Técnico";
            String siguiente = repository.generarSiguienteCodigo(tipoActual);
            txtCodigo.setText(siguiente);
        } catch (PersistenciaException e) {
            String prefijo = switch (cmbTipoPublicacion.getValue()) {
                case "Libro Literario" -> "PUB-LIT-0001";
                case "Artículo Académico" -> "PUB-ART-0001";
                default -> "PUB-TEC-0001";
            };
            txtCodigo.setText(prefijo);
        }
    }

    @FXML
    public void handleCambioTipoFormulario() {
        String tipo = cmbTipoPublicacion.getValue();
        if ("Libro Técnico".equals(tipo)) {
            lblCampoEspecifico1.setText("Área Temática:");
            cmbEspecifico1.setItems(FXCollections.observableArrayList(
                    "Programación", "Ciencias", "Matemáticas", "Ingeniería", "Diseño"
            ));
            cmbEspecifico1.getSelectionModel().selectFirst();

            lblCampoEspecifico2.setText("Nivel de Dificultad:");
            cmbEspecifico2.setVisible(true);
            cmbEspecifico2.setManaged(true);
            txtAnioPublicacion.setVisible(false);
            txtAnioPublicacion.setManaged(false);
            cmbEspecifico2.setItems(FXCollections.observableArrayList("Básico", "Intermedio", "Avanzado"));
            cmbEspecifico2.getSelectionModel().selectFirst();

        } else if ("Libro Literario".equals(tipo)) {
            lblCampoEspecifico1.setText("Género Literario:");
            cmbEspecifico1.setItems(FXCollections.observableArrayList(
                    "Novela", "Cuento", "Ensayo", "Ciencia Ficción", "Historia"
            ));
            cmbEspecifico1.getSelectionModel().selectFirst();

            lblCampoEspecifico2.setText("Idioma Original:");
            cmbEspecifico2.setVisible(true);
            cmbEspecifico2.setManaged(true);
            txtAnioPublicacion.setVisible(false);
            txtAnioPublicacion.setManaged(false);
            cmbEspecifico2.setItems(FXCollections.observableArrayList(
                    "Español", "Inglés", "Francés", "Portugués", "Alemán"
            ));
            cmbEspecifico2.getSelectionModel().selectFirst();

        } else {
            lblCampoEspecifico1.setText("Indexación:");
            cmbEspecifico1.setItems(FXCollections.observableArrayList(
                    "WoS", "Scopus", "SciELO", "Latindex", "Sin indexar"
            ));
            cmbEspecifico1.getSelectionModel().selectFirst();

            lblCampoEspecifico2.setText("Año de Publicación:");
            cmbEspecifico2.setVisible(false);
            cmbEspecifico2.setManaged(false);
            txtAnioPublicacion.setVisible(true);
            txtAnioPublicacion.setManaged(true);
        }

        if (!modoEdicion) {
            generarCodigoAutomatico();
        }
    }

    private void cargarEnFormulario(Publicacion p) {
        this.modoEdicion = true;
        txtCodigo.setText(p.getCodigo());
        txtTitulo.setText(p.getTitulo());
        txtAutor.setText(p.getAutor());
        txtTotalPaginas.setText(String.valueOf(p.getTotalPaginas()));
        txtPaginaActual.setText(String.valueOf(p.getPaginaActual()));
        txtNuevaPagina.setText(String.valueOf(p.getPaginaActual()));
        cmbEstadoManual.setValue(p.getEstado());

        if (p instanceof LibroTecnico lt) {
            cmbTipoPublicacion.setValue("Libro Técnico");
            handleCambioTipoFormulario();
            cmbEspecifico1.setValue(lt.getAreaTematica());
            cmbEspecifico2.setValue(lt.getNivelDificultad());
        } else if (p instanceof LibroLiterario ll) {
            cmbTipoPublicacion.setValue("Libro Literario");
            handleCambioTipoFormulario();
            cmbEspecifico1.setValue(ll.getGeneroLiterario());
            cmbEspecifico2.setValue(ll.getIdiomaOriginal());
        } else if (p instanceof ArticuloAcademico aa) {
            cmbTipoPublicacion.setValue("Artículo Académico");
            handleCambioTipoFormulario();
            cmbEspecifico1.setValue(aa.getIndexacion());
            txtAnioPublicacion.setText(String.valueOf(aa.getAnioPublicacion()));
        }
        actualizarModoFormulario(true, p.getCodigo());
    }

    @FXML
    public void handleGuardarPublicacion() {
        try {
            if (txtCodigo.getText() == null || txtCodigo.getText().isBlank()) {
                generarCodigoAutomatico();
            }
            Publicacion nueva = construirPublicacionDesdeFormulario(EstadoLectura.PENDIENTE);
            if (nueva.getPaginaActual() > 0 && nueva.getPaginaActual() < nueva.getTotalPaginas()) {
                nueva.setEstado(EstadoLectura.EN_LECTURA);
            } else if (nueva.getPaginaActual() == nueva.getTotalPaginas()) {
                nueva.setEstado(EstadoLectura.FINALIZADA);
            }
            repository.registrarPublicacion(nueva);
            cargarDatosDesdeBD();
            handleLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                    "Texto " + nueva.getCodigo() + " guardado en MySQL.");
        } catch (ValidacionNegocioException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Validación / Negocio", e.getMessage());
        }
    }

    @FXML
    public void handleModificarPublicacion() {
        Publicacion seleccionada = tablaPublicaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un texto de la tabla.");
            return;
        }
        try {
            Publicacion editada = construirPublicacionDesdeFormulario(seleccionada.getEstado());
            repository.actualizarPublicacion(editada);
            cargarDatosDesdeBD();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa",
                    "Texto " + editada.getCodigo() + " actualizado correctamente.");
        } catch (ValidacionNegocioException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Modificar", e.getMessage());
        }
    }

    @FXML
    public void handleEliminarPublicacion() {
        Publicacion seleccionada = tablaPublicaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un texto para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar el texto " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Se eliminará '" + seleccionada.getTitulo()
                + "' junto con todos sus highlights asociados. Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminarPublicacion(seleccionada.getCodigo());
            cargarDatosDesdeBD();
            handleLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminación Exitosa",
                    "Texto y sus highlights asociados eliminados de MySQL.");
        } catch (PersistenciaException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
        }
    }

    @FXML
    public void handleActualizarAvance() {
        Publicacion seleccionada = tablaPublicaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un texto de la tabla.");
            return;
        }
        try {
            int nuevaPag = Integer.parseInt(txtNuevaPagina.getText().trim());
            repository.actualizarAvanceLectura(seleccionada, nuevaPag);
            cargarDatosDesdeBD();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato inválido", "Ingresa un número entero válido para la página.");
        } catch (ValidacionNegocioException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo actualizar el avance", e.getMessage());
        }
    }

    @FXML
    public void handleCambiarEstado() {
        Publicacion seleccionada = tablaPublicaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null || cmbEstadoManual.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un texto y un estado.");
            return;
        }
        try {
            repository.cambiarEstadoManual(seleccionada, cmbEstadoManual.getValue());
            cargarDatosDesdeBD();
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Cambio de estado inválido", e.getMessage());
        }
    }

    @FXML
    public void handleAbrirMarcadorRapido() {
        if (listaObservable.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Catálogo vacío",
                    "Registra primero al menos un texto para guardar highlights.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/markyread/view/marcador-rapido-view.fxml"));
            Parent root = loader.load();

            MarcadorRapidoController rapidoController = loader.getController();
            Publicacion preseleccionada = tablaPublicaciones.getSelectionModel().getSelectedItem();
            rapidoController.inicializarDatos(repository, listaObservable, preseleccionada);

            Stage modal = new Stage();
            modal.setTitle("Marcador Rápido - Captura de Highlights desde Portapapeles");
            modal.initModality(Modality.WINDOW_MODAL);
            modal.initOwner(tablaPublicaciones.getScene().getWindow());
            modal.setScene(crearEscenaConEstilos(root));
            modal.showAndWait();

            cargarDatosDesdeBD();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Navegación",
                    "No se pudo abrir el Marcador Rápido: " + e.getMessage());
        }
    }

    @FXML
    public void handleAbrirMarcadores() {
        Publicacion seleccionada = tablaPublicaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona un texto de la tabla para gestionar sus highlights y exportar a Markdown.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/markyread/view/marcadores-view.fxml"));
            Parent root = loader.load();

            MarcadoresController subController = loader.getController();
            subController.inicializarDatos(repository, seleccionada);

            Stage modal = new Stage();
            modal.setTitle("Highlights y Exportación Markdown - " + seleccionada.getTitulo());
            modal.initModality(Modality.WINDOW_MODAL);
            modal.initOwner(tablaPublicaciones.getScene().getWindow());
            modal.setScene(crearEscenaConEstilos(root));
            modal.showAndWait();

            cargarDatosDesdeBD();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Navegación",
                    "No se pudo abrir la ventana de highlights: " + e.getMessage());
        }
    }

    private Scene crearEscenaConEstilos(Parent root) {
        Scene scene = new Scene(root);
        URL cssUrl = getClass().getResource("/com/markyread/view/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        return scene;
    }

    @FXML
    public void handleLimpiarFormulario() {
        tablaPublicaciones.getSelectionModel().clearSelection();
        txtTitulo.clear();
        txtAutor.clear();
        txtTotalPaginas.clear();
        txtPaginaActual.setText("0");
        txtAnioPublicacion.clear();
        actualizarModoFormulario(false, null);
        txtTitulo.requestFocus();
    }

    private Publicacion construirPublicacionDesdeFormulario(EstadoLectura estadoActual)
            throws ValidacionNegocioException {
        int totalPag;
        int pagActual;
        try {
            totalPag = Integer.parseInt(txtTotalPaginas.getText().trim());
            pagActual = Integer.parseInt(txtPaginaActual.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionNegocioException("Total de páginas y página actual deben ser números enteros.");
        }

        String tipo = cmbTipoPublicacion.getValue();
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String autor = txtAutor.getText();

        return switch (tipo) {
            case "Libro Técnico" -> new LibroTecnico(
                    codigo, titulo, autor, totalPag, pagActual, estadoActual,
                    cmbEspecifico1.getValue(), cmbEspecifico2.getValue()
            );
            case "Libro Literario" -> new LibroLiterario(
                    codigo, titulo, autor, totalPag, pagActual, estadoActual,
                    cmbEspecifico1.getValue(), cmbEspecifico2.getValue()
            );
            default -> {
                int anio;
                try {
                    anio = Integer.parseInt(txtAnioPublicacion.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionNegocioException("El año de publicación debe ser un número entero válido.");
                }
                yield new ArticuloAcademico(
                        codigo, titulo, autor, totalPag, pagActual, estadoActual,
                        anio, cmbEspecifico1.getValue()
                );
            }
        };
    }

    private void cargarDatosDesdeBD() {
        if (repository == null) return;
        try {
            listaObservable.setAll(repository.obtenerCatalogoCompleto());
            double tiempoPendiente = repository.calcularTiempoTotalPendienteCatalogo();
            lblResumenCatalogo.setText(String.format(
                    "Textos: %d | Tiempo pendiente estimado: %.1f min",
                    listaObservable.size(), tiempoPendiente
            ));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}