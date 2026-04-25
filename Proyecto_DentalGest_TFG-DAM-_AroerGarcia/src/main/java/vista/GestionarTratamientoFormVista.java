package vista;

import controller.HistorialController;
import controller.TratamientoController;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Historial;
import modelo.PiezaDental;
import modelo.Rol;
import modelo.Tratamiento;
import service.SesionService;
import service.UsuarioService;
import util.EstiloBoton;

import java.util.List;

public class GestionarTratamientoFormVista {

    private final int idCita;
    private final int idPaciente;

    // Modo: "Añadir", "Modificar", "Eliminar"
    private final String modo;

    // Solo usado en Modificar/Eliminar
    private final int idHistorial;

    private TratamientoController tratamientoController = new TratamientoController();
    private HistorialController historialController = new HistorialController();

    private TableView<Tratamiento> tablaTratamientos = new TableView<>();
    private ComboBox<PiezaDental> piezaCombo = new ComboBox<>();
    private TextField observacionesField = new TextField();
    private Label mensaje = new Label();

    // Constructor para AÑADIR (sin idHistorial)
    public GestionarTratamientoFormVista(int idCita, int idPaciente) {
        this.idCita      = idCita;
        this.idPaciente  = idPaciente;
        this.modo        = "Añadir";
        this.idHistorial = -1;
    }

    // Constructor para MODIFICAR / ELIMINAR (con idHistorial)
    public GestionarTratamientoFormVista(int idCita, int idPaciente, int idHistorial, String modo) {
        this.idCita      = idCita;
        this.idPaciente  = idPaciente;
        this.idHistorial = idHistorial;
        this.modo        = modo;
    }

    public Stage mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle(modo + " Tratamiento - Cita #" + idCita);

        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        BorderPane root = new BorderPane();

        // En añadir y modificar se muestra la tabla de tratamientos
        root.setCenter(crearTablaTratamientos());
        root.setBottom(crearFormulario(stage));
        cargarTratamientos();


        Scene scene = new Scene(root, 650, 450);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        return stage;
    }

    // Tratamientos
    private VBox crearTablaTratamientos() {

        TableColumn<Tratamiento, String> colNombre = new TableColumn<>("Tratamiento");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNombre()));
        colNombre.setPrefWidth(200);

        TableColumn<Tratamiento, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDescripcion()));
        colDescripcion.setPrefWidth(300);

        TableColumn<Tratamiento, String> colPrecio = new TableColumn<>("Precio €");
        colPrecio.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f", d.getValue().getPrecio())));
        colPrecio.setPrefWidth(100);

        tablaTratamientos.getColumns().addAll(colNombre, colDescripcion, colPrecio);
        tablaTratamientos.setPrefHeight(250);

        VBox box = new VBox(10, new Label("Selecciona un tratamiento:"), tablaTratamientos);
        box.setPadding(new Insets(15));

        return box;
    }

    //Formulario pieza - observaciones - boton guardar - boton actualizar
    private VBox crearFormulario(Stage stage) {

        piezaCombo.setItems(FXCollections.observableArrayList(PiezaDental.values()));
        piezaCombo.setValue(PiezaDental.P_00_Otros);

        observacionesField.setPromptText("Observaciones (opcional)");
        observacionesField.setPrefWidth(300);

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);

        form.add(new Label("Pieza dental:"), 0, 0);
        form.add(piezaCombo, 1, 0);

        form.add(new Label("Observaciones:"), 0, 1);
        form.add(observacionesField, 1, 1);

        // El boton cambia segun el modo
        Button btnAccion  = new Button(modo.equals("Añadir") ? "Guardar tratamiento" : "Otra opción");
        if(modo.equals("Añadir")){
            EstiloBoton.aplicar(btnAccion, "#5c8a5f", "#0db520", "#abe0ae");
        }else{
            btnAccion  = new Button(modo.equals("Modificar") ? "Actualizar tratamiento" : "Eliminar tratamiento");
            if(modo.equals("Modificar")){
                EstiloBoton.aplicar(btnAccion, "#49708f", "#1339d1", "#87bce8");
            }else {
                EstiloBoton.aplicar(btnAccion, "#ed8c8c", "#e80c22", "#f2aeb5");
            }
        }


        Button btnCancelar = new Button("Cancelar");
        EstiloBoton.aplicar(btnCancelar, "#989c9e", "#404242", "#d7dbdb");

        btnAccion.setOnAction(e -> {
            if (modo.equals("Añadir")) {
                guardar(stage);
            } else if (modo.equals("Modificar")) {
                modificar(stage);
            }else {
                eliminar(stage);
            }
        });

        btnCancelar.setOnAction(e -> stage.close());

        HBox botones= new HBox(10, btnAccion, btnCancelar);

        mensaje.setStyle("-fx-text-fill: red;");

        VBox box = new VBox(10, form, botones, mensaje);
        box.setPadding(new Insets(15));

        return box;
    }


    //GUARDAR (Añadir)
    private void guardar(Stage stage) {

        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mensaje.setText("Selecciona un tratamiento de la tabla.");
            return;
        }

        if (piezaCombo.getValue() == null) {
            mensaje.setText("Selecciona una pieza dental.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar inserción");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Quieres añadir el tratamiento '" + seleccionado.getNombre() + "'?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    Historial h = new Historial(
                            idPaciente,
                            idCita,
                            seleccionado.getId(),
                            piezaCombo.getValue(),
                            observacionesField.getText()
                    );

                    historialController.registrar(h);

                    mostrarAlerta("Tratamiento añadido",
                            "Se ha añadido '" + seleccionado.getNombre() + "' correctamente.");

                    stage.close();

                } catch (Exception e) {
                    mensaje.setText("Error al guardar: " + e.getMessage());
                }
            }
        });
    }

    //MODIFICAR
    private void modificar(Stage stage) {

        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mensaje.setText("Selecciona un tratamiento de la tabla.");
            return;
        }

        if (piezaCombo.getValue() == null) {
            mensaje.setText("Selecciona una pieza dental.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar modificación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Quieres modificar el tratamiento a '" + seleccionado.getNombre() + "'?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {

                try {
                    Historial h = new Historial(
                            idPaciente,
                            idCita,
                            seleccionado.getId(),
                            piezaCombo.getValue(),
                            observacionesField.getText()
                    );
                    h.setId(idHistorial);

                    historialController.modificar(h);

                    mostrarAlerta("Tratamiento actualizado", "Se ha actualizado a '" + seleccionado.getNombre() + "' correctamente.");

                    stage.close();

                } catch (Exception e) {
                    mensaje.setText("Error al modificar: " + e.getMessage());
                }
            }
        });
    }

    //ELIMINAR
    private void eliminar(Stage stage) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Seguro que quieres eliminar este tratamiento?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    historialController.eliminar(idHistorial);

                    mostrarAlerta("Tratamiento eliminado", "El tratamiento ha sido eliminado del historial.");

                    stage.close();

                } catch (Exception e) {
                    mensaje.setText("Error al eliminar: " + e.getMessage());
                }
            }
        });
    }

    //Cargar tratamientos
    private void cargarTratamientos() {

        try {
            List<Tratamiento> lista = tratamientoController.listarTodos();
            tablaTratamientos.setItems(FXCollections.observableArrayList(lista));
        } catch (Exception e) {
            mensaje.setText("Error cargando tratamientos.");
        }
    }


    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}