package com.markyread.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // parámetros centralizados como constantes
    private static final String URL = "jdbc:mysql://localhost:3306/markyread_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    // como usamos XAMPP lo dejamo en "".
    private static final String PASSWORD = "";

    private ConexionBD() {
        // constructor privado para evitar instanciación innecesaria xdd esta vez si
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión con MySQL: " + e.getMessage());
            }
        }
    }
}