package com.example.tarea_poo_guia_javafx_crud;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CrudController {
    @FXML private TextField txtCedula, txtNombre, txtApellido, txtEdad, txtCorreo;
    @FXML private ComboBox<String> cbEstadoCivil, cbCategoria;
    @FXML private RadioButton rbMatutina, rbVespertina, rbNocturna;
    @FXML private ToggleGroup tgJornada;
    @FXML private TextArea txtObservaciones;

    @FXML private TableView<Participante> tablaParticipantes;
    @FXML private TableColumn<Participante, Integer> colId;
    @FXML private TableColumn<Participante, String> colCedula, colNombre, colApellido, colCorreo, colEstadoCivil, colJornada, colCategoria;
    @FXML private TableColumn<Participante, Integer> colEdad;

    private Participante participanteSeleccionado;

    @FXML
    public void initialize() {
        cbEstadoCivil.getItems().addAll("Soltero", "Casado", "Divorciado", "Viudo");
        cbCategoria.getItems().addAll("Infantil", "Juvenil", "Adultos");

        tgJornada = new ToggleGroup();
        rbMatutina.setToggleGroup(tgJornada);
        rbVespertina.setToggleGroup(tgJornada);
        rbNocturna.setToggleGroup(tgJornada);

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCedula.setCellValueFactory(new PropertyValueFactory<>("cedula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colApellido.setCellValueFactory(new PropertyValueFactory<>("apellido"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colEstadoCivil.setCellValueFactory(new PropertyValueFactory<>("estadoCivil"));
        colJornada.setCellValueFactory(new PropertyValueFactory<>("jornada"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        tablaParticipantes.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                cargarDatosEnFormulario(newSelection);
            }
        });

        leerRegistros();
    }

    @FXML
    public void crearRegistro() {
        if (!validarCampos()) return;
        try {
            Connection con = Conexion.getInstancia().getConnection();
            String sql = "INSERT INTO participantes (cedula, nombre, apellido, edad, correo, estado_civil, jornada, categoria, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            prepararStatement(ps);
            ps.executeUpdate();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Participante registrado correctamente.");
            limpiarCampos();
            leerRegistros();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "Error al guardar (Posible correo duplicado): " + e.getMessage());
        }
    }

    @FXML
    public void leerRegistros() {
        ArrayList<Participante> lista = new ArrayList<>();
        try {
            Connection con = Conexion.getInstancia().getConnection();
            String sql = "SELECT * FROM participantes";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Participante(
                        rs.getInt("id"), rs.getString("cedula"), rs.getString("nombre"),
                        rs.getString("apellido"), rs.getInt("edad"), rs.getString("correo"),
                        rs.getString("estado_civil"), rs.getString("jornada"),
                        rs.getString("categoria"), rs.getString("observaciones")
                ));
            }
            tablaParticipantes.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "Error al cargar datos: " + e.getMessage());
        }
    }

    @FXML
    public void actualizarRegistro() {
        if (participanteSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "Seleccione un participante de la tabla.");
            return;
        }
        if (!validarCampos()) return;

        try {
            Connection con = Conexion.getInstancia().getConnection();
            String sql = "UPDATE participantes SET cedula=?, nombre=?, apellido=?, edad=?, correo=?, estado_civil=?, jornada=?, categoria=?, observaciones=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            prepararStatement(ps);
            ps.setInt(10, participanteSeleccionado.getId());
            ps.executeUpdate();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Participante actualizado.");
            limpiarCampos();
            leerRegistros();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "Error al actualizar: " + e.getMessage());
        }
    }

    @FXML
    public void eliminarRegistro() {
        if (participanteSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "Seleccione un participante de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmación");
        confirmacion.setContentText("¿Está seguro de eliminar el registro de " + participanteSeleccionado.getNombre() + "?");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                Connection con = Conexion.getInstancia().getConnection();
                String sql = "DELETE FROM participantes WHERE id = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, participanteSeleccionado.getId());
                ps.executeUpdate();

                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Registro eliminado.");
                limpiarCampos();
                leerRegistros();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error BD", "No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    private void prepararStatement(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtCedula.getText());
        ps.setString(2, txtNombre.getText());
        ps.setString(3, txtApellido.getText());
        ps.setInt(4, Integer.parseInt(txtEdad.getText()));
        ps.setString(5, txtCorreo.getText());
        ps.setString(6, cbEstadoCivil.getValue());
        RadioButton seleccionado = (RadioButton) tgJornada.getSelectedToggle();
        ps.setString(7, seleccionado.getText());
        ps.setString(8, cbCategoria.getValue());
        ps.setString(9, txtObservaciones.getText());
    }

    private void cargarDatosEnFormulario(Participante p) {
        participanteSeleccionado = p;
        txtCedula.setText(p.getCedula());
        txtNombre.setText(p.getNombre());
        txtApellido.setText(p.getApellido());
        txtEdad.setText(String.valueOf(p.getEdad()));
        txtCorreo.setText(p.getCorreo());
        cbEstadoCivil.setValue(p.getEstadoCivil());
        cbCategoria.setValue(p.getCategoria());
        txtObservaciones.setText(p.getObservaciones());

        if (p.getJornada().equals("Matutina")) rbMatutina.setSelected(true);
        else if (p.getJornada().equals("Vespertina")) rbVespertina.setSelected(true);
        else if (p.getJornada().equals("Nocturna")) rbNocturna.setSelected(true);
    }

    @FXML
    public void limpiarCampos() {
        txtCedula.clear(); txtNombre.clear(); txtApellido.clear();
        txtEdad.clear(); txtCorreo.clear(); txtObservaciones.clear();
        cbEstadoCivil.setValue(null); cbCategoria.setValue(null);
        if (tgJornada.getSelectedToggle() != null) {
            tgJornada.getSelectedToggle().setSelected(false);
        }
        participanteSeleccionado = null;
    }

    private boolean validarCampos() {
        if (txtCedula.getText().isEmpty() || txtNombre.getText().isEmpty() || txtApellido.getText().isEmpty() ||
                txtEdad.getText().isEmpty() || txtCorreo.getText().isEmpty() || cbEstadoCivil.getValue() == null ||
                tgJornada.getSelectedToggle() == null || cbCategoria.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "Ningún campo obligatorio puede estar vacío.");
            return false;
        }

        if (!txtCedula.getText().matches("\\d+")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "La cédula debe contener solo números.");
            return false;
        }

        try {
            int edad = Integer.parseInt(txtEdad.getText());
            if (edad <= 5) {
                mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "La edad debe ser mayor a 5 años.");
                return false;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "La edad debe ser un número entero.");
            return false;
        }

        if (!txtCorreo.getText().contains("@")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", "El correo debe contener '@'.");
            return false;
        }
        return true;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}