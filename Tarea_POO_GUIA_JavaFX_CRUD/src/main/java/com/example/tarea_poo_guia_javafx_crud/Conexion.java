package com.example.tarea_poo_guia_javafx_crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static Conexion instancia;
    private Connection connection;

    private final String URL = "jdbc:postgresql://localhost:5432/natacion_db";
    private final String USER = "postgres";
    private final String PASS = "Iblame2007*";

    private Conexion() {
        try {
            connection = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Mensaje: Conexión exitosa a la base de datos PostgreSQL");
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
    }

    public static Conexion getInstancia() {
        if (instancia == null) {
            instancia = new Conexion();
        }
        return instancia;
    }

    public Connection getConnection() {
        return connection;
    }
}