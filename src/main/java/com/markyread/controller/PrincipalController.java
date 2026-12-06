package com.markyread.controller;

import com.markyread.persistence.ConexionBD;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.sql.Connection;
import java.sql.SQLException;

public class PrincipalController {

    @FXML
    private Label lblEstadoInicio;

    @FXML
    public void initialize() {
        try (Connection conn = ConexionBD.obtenerConexion()) {
            if (conn != null && !conn.isClosed()) {
                lblEstadoInicio.setText("¡Conexión exitosa a MySQL (markyread_db)!");
                lblEstadoInicio.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e7e34;");
            }
        } catch (SQLException e) {
            lblEstadoInicio.setText("Error de conexión MySQL: " + e.getMessage());
            lblEstadoInicio.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #c0392b;");
        }
    }
}