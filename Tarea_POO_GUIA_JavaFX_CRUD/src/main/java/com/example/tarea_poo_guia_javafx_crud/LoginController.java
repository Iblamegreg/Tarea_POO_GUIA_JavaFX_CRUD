package com.example.tarea_poo_guia_javafx_crud;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;

    @FXML
    protected void onIngresarClick(ActionEvent event) {
        try {
            String usuario = txtUsuario.getText();
            String password = txtPassword.getText();

            if (usuario.isEmpty() || password.isEmpty()) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "Existen campos requeridos vacíos.");
                return;
            }

            if (usuario.equals("admin") && password.equals("1234")) {
                // Cambiar a la ventana CRUD
                FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("crud-view.fxml"));
                Stage stage = new Stage();
                stage.setTitle("CRUD de Participantes");
                stage.setScene(new Scene(fxmlLoader.load(), 900, 600));
                stage.show();

                // Cerrar ventana de login
                ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "Credenciales incorrectas (Usa admin/1234).");
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Excepción", e.getMessage());
        }
    }

    @FXML
    protected void onSalirClick() {
        System.exit(0);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}