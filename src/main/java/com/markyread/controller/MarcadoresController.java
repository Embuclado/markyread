package com.markyread.controller;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ReglaNegocioException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.Marcador;
import com.markyread.model.Publicacion;
import com.markyread.persistence.BibliotecaRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MarcadoresController {

    @FXML private Label lblTituloObra;
    @FXML private Label lblInfoReglaR2;

    @FXML private TableView<Marcador> tablaMarcadores;
    @FXML private TableColumn<Marcador, String> colIdMarcador;
    @FXML private TableColumn<Marcador, Integer> colPagina;
    @FXML private TableColumn<Marcador, String> colEtiqueta;
    @FXML private TableColumn<Marcador, String> colSeccion;
    @FXML private TableColumn<Marcador, String> colCita;

    @FXML private TextArea txtVistaPreviaMd;

    @FXML private TextField txtPaginaMarcador;
    @FXML private ComboBox<String> cmbEtiqueta;
    @FXML private TextField txtTituloSeccion;
    @FXML private TextArea txtCitaDestacada;
    @FXML private TextArea txtNotaPersonal;
    @FXML private Label lblFeedbackManual;
    @FXML private CheckBox chkArchivarAlExportar;

    private BibliotecaRepository repository;
    private Publicacion publicacionActual;
    private final ObservableList<Marcador> marcadoresObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colIdMarcador.setCellValueFactory(new PropertyValueFactory<>("idMarcador"));
        colPagina.setCellValueFactory(new PropertyValueFactory<>("numeroPagina"));
        colEtiqueta.setCellValueFactory(new PropertyValueFactory<>("etiqueta"));
        colSeccion.setCellValueFactory(new PropertyValueFactory<>("tituloSeccion"));
        colCita.setCellValueFactory(new PropertyValueFactory<>("citaDestacada"));

        cmbEtiqueta.setItems(FXCollections.observableArrayList(
                "Cita clave", "Importante", "Definición", "Duda", "Resumen"
        ));
        cmbEtiqueta.getSelectionModel().selectFirst();
        tablaMarcadores.setItems(marcadoresObservable);
    }

    public void inicializarDatos(BibliotecaRepository repository, Publicacion publicacion) {
        this.repository = repository;
        this.publicacionActual = publicacion;
        if (publicacion.getPaginaActual() > 0) {
            txtPaginaMarcador.setText(String.valueOf(publicacion.getPaginaActual()));
        }
        refrescarVista();
    }

    private void refrescarVista() {
        lblTituloObra.setText(publicacionActual.getCodigo() + " - " + publicacionActual.getTitulo()
                + " [" + publicacionActual.getEstado().name() + "]");
        marcadoresObservable.setAll(publicacionActual.getMarcadores());
        lblInfoReglaR2.setText("Highlights registrados: " + marcadoresObservable.size()
                + " / " + Publicacion.MAX_MARCADORES_POR_OBRA
                + " (máximo " + Publicacion.MAX_MARCADORES_POR_PAGINA + " por página)");

        txtVistaPreviaMd.setText(publicacionActual.generarContenidoMarkdown());
    }

    @FXML
    public void handlePegarPortapapeles() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        if (clipboard.hasString() && clipboard.getString() != null && !clipboard.getString().isBlank()) {
            txtCitaDestacada.setText(clipboard.getString().trim());
            lblFeedbackManual.setStyle("-fx-text-fill: #2f5597; -fx-font-weight: bold;");
            lblFeedbackManual.setText("Cita pegada desde el portapapeles.");
        } else {
            lblFeedbackManual.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
            lblFeedbackManual.setText("No hay texto copiado en el portapapeles.");
        }
    }

    @FXML
    public void handleAgregarMarcador() {
        try {
            int pagina = Integer.parseInt(txtPaginaMarcador.getText().trim());
            repository.crearMarcadorEnPublicacion(
                    publicacionActual,
                    pagina,
                    txtTituloSeccion.getText(),
                    txtCitaDestacada.getText(),
                    txtNotaPersonal.getText(),
                    cmbEtiqueta.getValue()
            );

            txtCitaDestacada.clear();
            txtNotaPersonal.clear();
            refrescarVista();

            lblFeedbackManual.setStyle("-fx-text-fill: #1e7e34; -fx-font-weight: bold;");
            lblFeedbackManual.setText("Highlight guardado (Pág. " + pagina + "). Sigue pegando o exporta a .MD.");

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Dato inválido", "El número de página debe ser un entero.");
        } catch (ValidacionNegocioException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Validación / Regla R2", e.getMessage());
        }
    }

    @FXML
    public void handleEliminarMarcador() {
        Marcador sel = tablaMarcadores.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un highlight de la tabla.");
            return;
        }
        try {
            repository.eliminarMarcador(publicacionActual, sel.getIdMarcador());
            refrescarVista();
            lblFeedbackManual.setStyle("-fx-text-fill: #595959; -fx-font-weight: bold;");
            lblFeedbackManual.setText("Highlight " + sel.getIdMarcador() + " eliminado.");
        } catch (PersistenciaException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    public void handleExportarMarkdown() {
        try {
            Path carpetaSalida = Paths.get("exportaciones_md");
            Path archivoGenerado = repository.exportarMarcadoresYArchivar(
                    publicacionActual, carpetaSalida, chkArchivarAlExportar.isSelected()
            );
            refrescarVista();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exportación Markdown Exitosa",
                    "Archivo .md generado en:\n" + archivoGenerado.toAbsolutePath());
        } catch (PersistenciaException | ReglaNegocioException | IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al exportar Markdown", e.getMessage());
        }
    }

    @FXML
    public void handleCerrar() {
        Stage stage = (Stage) tablaMarcadores.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}