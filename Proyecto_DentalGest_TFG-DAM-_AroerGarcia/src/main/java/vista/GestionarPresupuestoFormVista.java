package vista;

import controller.PacienteController;
import controller.PresupuestoController;
import controller.PresupuestoTratamientoController;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;
import modelo.Rol;
import service.SesionService;
import util.EstiloBoton;

import java.util.List;

public class GestionarPresupuestoFormVista {

    private final Presupuesto presupuesto;

    private PresupuestoController controller = new PresupuestoController();
    private PresupuestoTratamientoController ptController = new PresupuestoTratamientoController();
    private PacienteController pacienteController = new PacienteController();

    private TextField observacionesField = new TextField();
    private Label lblTotal = new Label();
    private Label lblPaciente = new Label();
    private Label lblFecha = new Label();

    private TableView<PresupuestoTratamiento> tablaTratamientos = new TableView<>();

    private Label mensaje = new Label();

    private Stage stage;

    public GestionarPresupuestoFormVista(Presupuesto presupuesto) {
        this.presupuesto = presupuesto;
    }

    public Stage mostrar(Stage stageAnterior) {

        stage = new Stage();
        stage.setTitle("Gestionar Presupuesto #" + presupuesto.getId());
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        BorderPane root = new BorderPane();
        root.setCenter(crearFormulario());
        root.setBottom(crearBotones());

        cargarDatos();

        Scene scene = new Scene(root, 650, 480);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        return stage;
    }

    //Formulario
    private VBox crearFormulario() {

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);

        // Campos no editables
        form.add(etiqueta("Presupuesto #:"), 0, 0);
        form.add(new Label(String.valueOf(presupuesto.getId())), 1, 0);

        form.add(etiqueta("Paciente:"), 0, 1);
        form.add(lblPaciente, 1, 1);

        form.add(etiqueta("Fecha:"), 0, 2);
        form.add(lblFecha, 1, 2);

        form.add(etiqueta("Total:"), 0, 3);
        form.add(lblTotal, 1, 3);

        // Campo editable
        form.add(etiqueta("Observaciones:"), 0, 4);
        observacionesField.setPrefWidth(350);
        form.add(observacionesField, 1, 4);

        // Tabla de tratamientos
        Label lblTratamientos = new Label("Tratamientos del presupuesto:");
        lblTratamientos.setStyle("-fx-font-weight: bold;");

        TableColumn<PresupuestoTratamiento, String> colNombre = new TableColumn<>("Tratamiento");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getNombreTratamiento() != null ? d.getValue().getNombreTratamiento() : "-"));
        colNombre.setPrefWidth(180);

        TableColumn<PresupuestoTratamiento, String> colPieza = new TableColumn<>("Pieza");
        colPieza.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getPiezaDental() != null ? d.getValue().getPiezaDental().name() : "-"));
        colPieza.setPrefWidth(120);

        TableColumn<PresupuestoTratamiento, String> colObservaciones = new TableColumn<>("Observaciones");
        colObservaciones.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getObservaciones()));
        colObservaciones.setPrefWidth(170);

        TableColumn<PresupuestoTratamiento, String> colPrecio = new TableColumn<>("Precio €");
        colPrecio.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f", d.getValue().getPrecioAplicado())));
        colPrecio.setPrefWidth(80);

        tablaTratamientos.getColumns().addAll(colNombre, colPieza, colObservaciones, colPrecio);
        tablaTratamientos.setPrefHeight(150);

        mensaje.setStyle("-fx-text-fill: red;");

        VBox box = new VBox(10, form, lblTratamientos, tablaTratamientos, mensaje);
        box.setPadding(new Insets(20));
        return box;
    }

    //Botones
    private HBox crearBotones() {

        Button btnActualizar = new Button("Actualizar");
        EstiloBoton.aplicar(btnActualizar, "#49708f", "#1339d1", "#87bce8");

        Button btnEliminar = new Button("Eliminar");
        EstiloBoton.aplicar(btnEliminar, "#ed8c8c", "#e80c22", "#f2aeb5");

        Button btnCancelar = new Button("Cancelar");
        EstiloBoton.aplicar(btnCancelar, "#989c9e", "#404242", "#d7dbdb");

        btnActualizar.setOnAction(e -> actualizar());
        btnEliminar.setOnAction(e -> eliminar());
        btnCancelar.setOnAction(e -> stage.close());

        HBox botones;

        if(!SesionService.getUsuario().getRol().equals(Rol.ADMINISTRADOR_A)){

            botones = new HBox(10, btnActualizar, btnCancelar);
        }else {
            botones = new HBox(10, btnActualizar, btnEliminar, btnCancelar);

        }
        botones.setPadding(new Insets(10, 20, 15, 20));
        return botones;
    }

    //Cargar datos
    private void cargarDatos() {
        try {
            // Datos no editables
            String nombrePaciente = pacienteController
                    .buscarPacientePorId(presupuesto.getIdPaciente())
                    .getNombre();
            lblPaciente.setText(nombrePaciente);
            lblFecha.setText(presupuesto.getFecha() != null ? presupuesto.getFecha().toString() : "-");
            lblTotal.setText(String.format("%.2f €", presupuesto.getTotal()));
            lblTotal.setStyle("-fx-font-weight: bold;");

            // Campo editable
            observacionesField.setText(presupuesto.getObservaciones() != null ? presupuesto.getObservaciones() : "");

            // Tratamientos
            List<PresupuestoTratamiento> tratamientos = ptController.listarPorPresupuesto(presupuesto.getId());
            tablaTratamientos.setItems(FXCollections.observableArrayList(tratamientos));

        } catch (Exception e) {
            mensaje.setText("Error cargando datos: " + e.getMessage());
        }
    }



    //Lógica
    private void actualizar() {

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar actualización");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres actualizar el presupuesto #"
                + presupuesto.getId() + "?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    presupuesto.setObservaciones(observacionesField.getText());
                    controller.modificar(presupuesto);

                    mostrarAlerta("Actualizado", "Presupuesto actualizado correctamente.");
                    stage.close();

                } catch (Exception e) {
                    mensaje.setText("Error al actualizar: " + e.getMessage());
                }
            }
        });
    }

    private void eliminar() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres eliminar el presupuesto #" + presupuesto.getId() + "?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    controller.eliminar(presupuesto.getId());
                    mostrarAlerta("Eliminado", "Presupuesto eliminado correctamente.");
                    stage.close();
                } catch (Exception e) {
                    mensaje.setText("Error al eliminar: " + e.getMessage());
                }
            }
        });
    }

    //Aux
    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-weight: bold;");
        return l;
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}