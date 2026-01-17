package com.example.interfazproyecto1;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.example.interfazproyecto1.supabase.SupabaseClient;

import java.util.List;
import java.util.Optional;

public class Controladordelapp {

    @FXML private TableView<Libro> tablaLibros;
    @FXML private TableColumn<Libro, String> colTitulo;
    @FXML private TableColumn<Libro, String> colAutor;
    @FXML private TableColumn<Libro, String> colEditorial;
    @FXML private TableColumn<Libro, String> colIsbn;

    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtIsbn;
    @FXML private TextField txtEditorial;
    @FXML private TextField txtBuscar;

    @FXML private Button btnAgregar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    private ObservableList<Libro> listaLibros;
    private ObservableList<Libro> listaFiltrada;
    private Libro libroSeleccionado;

    @FXML
    public void initialize() {
        try {
            // Configurar columnas
            colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
            colAutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAutor()));
            colEditorial.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEditorial()));
            colIsbn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIsbn()));

            // Cargar todos los libros
            cargarLibros();

            // Listener para selección de fila
            tablaLibros.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    libroSeleccionado = newSelection;
                    cargarDatosEnFormulario(newSelection);
                }
            });

            // Listener para búsqueda
            txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrarLibros(newVal));

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al cargar libros",
                    "No se pudieron cargar los libros: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void cargarLibros() {
        try {
            List<Libro> libros = SupabaseClient.obtenerTodosLibros();
            listaLibros = FXCollections.observableArrayList(libros);
            listaFiltrada = FXCollections.observableArrayList(libros);
            tablaLibros.setItems(listaFiltrada);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudieron cargar los libros", Alert.AlertType.ERROR);
        }
    }

    private void filtrarLibros(String criterio) {
        if (criterio == null || criterio.trim().isEmpty()) {
            listaFiltrada.setAll(listaLibros);
            return;
        }

        String filtro = criterio.toLowerCase();
        listaFiltrada.setAll(
                listaLibros.stream()
                        .filter(libro ->
                                libro.getNombre().toLowerCase().contains(filtro) ||
                                        libro.getAutor().toLowerCase().contains(filtro) ||
                                        libro.getIsbn().toLowerCase().contains(filtro) ||
                                        libro.getEditorial().toLowerCase().contains(filtro)
                        )
                        .toList()
        );
    }

    private void cargarDatosEnFormulario(Libro libro) {
        txtTitulo.setText(libro.getNombre());
        txtAutor.setText(libro.getAutor());
        txtIsbn.setText(libro.getIsbn());
        txtEditorial.setText(libro.getEditorial());
    }

    @FXML
    private void agregarLibro(ActionEvent event) {
        if (!validarCampos()) {
            mostrarAlerta("Campos incompletos",
                    "Por favor, completa al menos el título del libro.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            boolean resultado = SupabaseClient.agregarLibro(
                    txtTitulo.getText(),
                    txtAutor.getText(),
                    txtIsbn.getText(),
                    txtEditorial.getText()
            );

            if (resultado) {
                mostrarAlerta("Éxito",
                        "Libro agregado correctamente.",
                        Alert.AlertType.INFORMATION);
                cargarLibros();
                limpiarCampos(null);
            } else {
                mostrarAlerta("Error",
                        "No se pudo agregar el libro.",
                        Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error de conexión",
                    "No se pudo agregar el libro: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void actualizarLibro(ActionEvent event) {
        if (libroSeleccionado == null) {
            mostrarAlerta("Sin selección",
                    "Por favor, selecciona un libro de la tabla para actualizar.",
                    Alert.AlertType.WARNING);
            return;
        }

        if (!validarCampos()) {
            mostrarAlerta("Campos incompletos",
                    "Por favor, completa al menos el título del libro.",
                    Alert.AlertType.WARNING);
            return;
        }

        try {
            boolean resultado = SupabaseClient.actualizarLibro(
                    libroSeleccionado.getIdlibro(),
                    txtTitulo.getText(),
                    txtAutor.getText(),
                    txtIsbn.getText(),
                    txtEditorial.getText()
            );

            if (resultado) {
                mostrarAlerta("Éxito",
                        "Libro actualizado correctamente.",
                        Alert.AlertType.INFORMATION);
                cargarLibros();
                limpiarCampos(null);
            } else {
                mostrarAlerta("Error",
                        "No se pudo actualizar el libro.",
                        Alert.AlertType.ERROR);
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error de conexión",
                    "No se pudo actualizar el libro: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarLibro(ActionEvent event) {
        if (libroSeleccionado == null) {
            mostrarAlerta("Sin selección",
                    "Por favor, selecciona un libro de la tabla para eliminar.",
                    Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setHeaderText("Confirmar eliminación");
        confirmacion.setContentText("¿Estás seguro de que deseas eliminar el libro \"" +
                libroSeleccionado.getNombre() + "\"?");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = SupabaseClient.eliminarLibro(libroSeleccionado.getIdlibro());

                if (eliminado) {
                    mostrarAlerta("Éxito",
                            "Libro eliminado correctamente.",
                            Alert.AlertType.INFORMATION);
                    cargarLibros();
                    limpiarCampos(null);
                } else {
                    mostrarAlerta("Error",
                            "No se pudo eliminar el libro.",
                            Alert.AlertType.ERROR);
                }

            } catch (Exception e) {
                e.printStackTrace();
                mostrarAlerta("Error de conexión",
                        "No se pudo eliminar el libro: " + e.getMessage(),
                        Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void limpiarCampos(ActionEvent event) {
        txtTitulo.clear();
        txtAutor.clear();
        txtIsbn.clear();
        txtEditorial.clear();
        libroSeleccionado = null;
        tablaLibros.getSelectionModel().clearSelection();
    }

    private boolean validarCampos() {
        return txtTitulo.getText() != null && !txtTitulo.getText().trim().isEmpty();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}