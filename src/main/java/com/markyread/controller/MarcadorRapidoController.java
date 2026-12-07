package com.markyread.controller;

import com.markyread.exception.PersistenciaException;
import com.markyread.exception.ReglaNegocioException;
import com.markyread.exception.ValidacionNegocioException;
import com.markyread.model.EstadoLectura;
import com.markyread.model.Publicacion;
import com.markyread.persistence.BibliotecaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.List;

public class MarcadorRapidoController {

    @FXML private ComboBox<Publicacion> cmbLibroLectura;
    @FXML private Label lblDetalleLibro;
    @FXML private TextField txtPaginaHighlight;
    @FXML private ComboBox<String> cmbEtiquetaRapida;
    @FXML private CheckBox chkActualizarProgreso;
    @FXML private TextField txtSeccionRapida;
    @FXML private TextArea txtCitaRapida;
    @FXML private TextField txtNotaRapida;
    @FXML private Label lblFeedbackRapido;

    private BibliotecaRepository repository;

    @FXML
    public void initialize() {
        cmbEtiquetaRapida.setItems(FXCollections.observableArrayList(
                "Cita clave", "Importante", "Definición", "Duda", "Resumen"
        ));
        cmbEtiquetaRapida.getSelectionModel().selectFirst();

        cmbLibroLectura.setConverter(new StringConverter<>() {
            @Override
            public String toString(Publicacion p) {
                if (p == null) return "";
                return p.getCodigo() + " - " + p.getTitulo() + " (" + p.getTipoNombre() + ")";
            }

            @Override
            public Publicacion fromString(String string) {
                return null;
            }
        });

        cargarTextoDesdePortapapeles(false);
    }

    public void inicializarDatos(BibliotecaRepository repository,
                                 List<Publicacion> catalogo,
                                 Publicacion preseleccionada) {
        this.repository = repository;

        List<Publicacion> disponibles = catalogo.stream()
                .filter(p -> p.getEstado() != EstadoLectura.ARCHIVADA)
                .toList();

        cmbLibroLectura.setItems(FXCollections.observableArrayList(disponibles));

        if (preseleccionada != null && preseleccionada.getEstado() != EstadoLectura.ARCHIVADA) {
            cmbLibroLectura.setValue(preseleccionada);
        } else if (!disponibles.isEmpty()) {
            Publicacion enLectura = disponibles.stream()
                    .filter(p -> p.getEstado() == EstadoLectura.EN_LECTURA)
                    .findFirst()
                    .orElse(disponibles.get(0));
            cmbLibroLectura.setValue(enLectura);
        }

        handleCambioLibro();
    }

    @FXML
    public void handleCambioLibro() {
        Publicacion sel = cmbLibroLectura.getValue();
        if (sel != null) {
            lblDetalleLibro.setText(String.format(
                    "Rango válido: pág. 1 a %d | Pág. actual: %d | Highlights: %d / %d (máx. %d por pág.)",
                    sel.getTotalPaginas(),
                    sel.getPaginaActual(),
                    sel.getMarcadores().size(),
                    Publicacion.MAX_MARCADORES_POR_OBRA,
                    Publicacion.MAX_MARCADORES_POR_PAGINA
            ));
            if (sel.getPaginaActual() > 0) {
                txtPaginaHighlight.setText(String.valueOf(sel.getPaginaActual()));
            } else {
                txtPaginaHighlight.setText("1");
            }
        }
    }

    @FXML
    public void handlePegarPortapapeles() {
        cargarTextoDesdePortapapeles(true);
    }

    private void cargarTextoDesdePortapapeles(boolean mostrarAvisoSiVacio) {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        if (clipboard.hasString() && clipboard.getString() != null && !clipboard.getString().isBlank()) {
            txtCitaRapida.setText(clipboard.getString().trim());
            lblFeedbackRapido.setStyle("-fx-text-fill: #2f5597; -fx-font-weight: bold;");
            lblFeedbackRapido.setText("Texto pegado desde el portapapeles.");
        } else if (mostrarAvisoSiVacio) {
            lblFeedbackRapido.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
            lblFeedbackRapido.setText("El portapapeles no contiene texto copiado en este momento.");
        }
    }

    @FXML
    public void handleGuardarHighlightRapido() {
        Publicacion texto = cmbLibroLectura.getValue();
        if (texto == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Texto requerido",
                    "Selecciona un texto disponible (no archivado).");
            return;
        }

        try {
            int pagina = Integer.parseInt(txtPaginaHighlight.getText().trim());

            repository.crearMarcadorEnPublicacion(
                    texto,
                    pagina,
                    txtSeccionRapida.getText(),
                    txtCitaRapida.getText(),
                    txtNotaRapida.getText(),
                    cmbEtiquetaRapida.getValue()
            );

            if (chkActualizarProgreso.isSelected() && pagina > texto.getPaginaActual()) {
                repository.actualizarAvanceLectura(texto, pagina);
            }

            txtCitaRapida.clear();
            txtNotaRapida.clear();
            handleCambioLibro();

            lblFeedbackRapido.setStyle("-fx-text-fill: #1e7e34; -fx-font-weight: bold;");
            lblFeedbackRapido.setText("Highlight guardado en '" + texto.getTitulo()
                    + "' (Pág. " + pagina + "). Puedes copiar otra cita y pegarla.");

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Página inválida", "Ingresa un número entero válido para la página.");
        } catch (ValidacionNegocioException | ReglaNegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Validación / Regla R2", e.getMessage());
        }
    }

    @FXML
    public void handleCerrar() {
        Stage stage = (Stage) cmbLibroLectura.getScene().getWindow();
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