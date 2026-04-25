package vista;

import controller.PacienteController;
import controller.PresupuestoController;
import controller.PresupuestoTratamientoController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;
import service.SesionService;
import util.EstiloBoton;

import java.util.List;

public class PresupuestoFormVista {

    private PresupuestoController controller = new PresupuestoController();
    private PresupuestoTratamientoController ptController = new PresupuestoTratamientoController();
    private PacienteController pacienteController = new PacienteController();

    private TableView<Presupuesto> tabla = new TableView<>();

    private TextField buscarField = new TextField();
    private Label mensaje = new Label();

    private ObservableList<Presupuesto> listaPresupuestos = FXCollections.observableArrayList();
    private FilteredList<Presupuesto> listaFiltrada;

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Presupuestos - (" + SesionService.getUsuario().getNombre() + ")");

        BorderPane root = new BorderPane();

        root.setTop(crearTop(stage, stageAnterior));
        root.setCenter(crearCentro(stage));

        buscarField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (listaFiltrada == null) return;
            listaFiltrada.setPredicate(p -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String filtro = newVal.toLowerCase();
                if (String.valueOf(p.getId()).contains(filtro)) return true;
                if (String.valueOf(p.getIdPaciente()).contains(filtro)) return true;
                if (p.getFecha() != null && p.getFecha().toString().contains(filtro)) return true;
                if (p.getObservaciones() != null && p.getObservaciones().toLowerCase().contains(filtro)) return true;
                try {
                    String nombrePaciente = pacienteController.buscarPacientePorId(p.getIdPaciente()).getNombre().toLowerCase();
                    if (nombrePaciente.contains(filtro)) return true;
                } catch (Exception ignored) {}
                if (String.valueOf(p.getTotal()).contains(filtro)) return true;

                return false;
            });
        });

        cargarPresupuestos();

        // Fondo
        StackPane fondo = new StackPane();
        try {
            Image imagen = new Image(getClass().getResource("/imagenes/LogoFondo_Bajo.png").toExternalForm());
            ImageView fondoImg = new ImageView(imagen);
            fondoImg.setPreserveRatio(false);
            fondoImg.fitWidthProperty().bind(stage.widthProperty());
            fondoImg.fitHeightProperty().bind(stage.heightProperty());
            fondo.getChildren().add(fondoImg);
        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen de fondo");
        }

        fondo.getChildren().add(root);

        Scene scene = new Scene(fondo, 900, 550);
        stage.setScene(scene);
        stage.show();

        stageAnterior.hide();
    }

    // Top
    private VBox crearTop(Stage stage, Stage stageAnterior) {

        Button btnVolver = new Button("Volver");
        EstiloBoton.aplicar(btnVolver, "#989c9e", "#404242", "#d7dbdb");
        btnVolver.setOnAction(e -> {
            stage.close();
            stageAnterior.show();
        });

        Button btnLimpiar = new Button("Limpiar");
        EstiloBoton.aplicar(btnLimpiar, "#989c9e", "#404242", "#d7dbdb");
        btnLimpiar.setOnAction(e -> buscarField.clear());

        HBox buscador = new HBox(10, new Label("Buscar:"), buscarField, btnLimpiar);

        VBox top = new VBox(10, btnVolver, buscador);
        top.setPadding(new Insets(10));
        return top;
    }

    // Centro
    private VBox crearCentro(Stage stage) {

        Button btnVerPresupuesto = new Button("Ver Presupuesto");
        EstiloBoton.aplicar(btnVerPresupuesto, "#989c9e", "#a88508", "#e0cf92");

        Button btnGenerarFactura = new Button("Generar Factura");
        EstiloBoton.aplicar(btnGenerarFactura, "#5c8a5f", "#0db520", "#abe0ae");

        Button btnEditar = new Button("Editar");
        EstiloBoton.aplicar(btnEditar, "#989c9e", "#a88508", "#e0cf92");

        btnVerPresupuesto.setOnAction(e -> {
            Presupuesto seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarAlerta("Faltan datos", "Selecciona un presupuesto primero");
                return;
            }
            try {
                List<PresupuestoTratamiento> tratamientos = ptController.listarPorPresupuesto(seleccionado.getId());
                seleccionado.setTratamientos(tratamientos);
                String nombrePaciente = pacienteController.buscarPacientePorId(seleccionado.getIdPaciente()).getNombre();
                new VistaDocumentoPresupuesto(seleccionado, nombrePaciente).mostrar(stage);
            } catch (Exception ex) {
                mostrarAlerta("Error", "No se pudo abrir el presupuesto: " + ex.getMessage());
            }
        });

        btnGenerarFactura.setOnAction(e -> {
            Presupuesto seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarAlerta("Faltan datos", "Selecciona un presupuesto primero");
                return;
            }
            GestionarFacturaFormVista vista = new GestionarFacturaFormVista(seleccionado);
            Stage nuevaVentana = vista.mostrar(stage);
            nuevaVentana.setOnHidden(event -> cargarPresupuestos());
        });

        btnEditar.setOnAction(e -> {
            Presupuesto seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarAlerta("Faltan datos", "Selecciona un presupuesto primero");
                return;
            }
            GestionarPresupuestoFormVista vista = new GestionarPresupuestoFormVista(seleccionado);
            Stage nuevaVentana = vista.mostrar(stage);
            nuevaVentana.setOnHidden(event -> cargarPresupuestos());
        });

        HBox botones = new HBox(15, btnVerPresupuesto, btnGenerarFactura, btnEditar);
        botones.setPadding(new Insets(10, 0, 0, 0));

        VBox box = new VBox(10, crearTabla(), botones, mensaje);
        box.setPadding(new Insets(10));
        return box;
    }

    // Tabla
    private TableView<Presupuesto> crearTabla() {

        TableColumn<Presupuesto, String> colId = new TableColumn<>("Presupuesto #");
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(100);

        TableColumn<Presupuesto, String> colPaciente = new TableColumn<>("Paciente");
        colPaciente.setCellValueFactory(d -> {
            try {
                String nombre = pacienteController.buscarPacientePorId(d.getValue().getIdPaciente()).getNombre();
                return new javafx.beans.property.SimpleStringProperty(nombre);
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("?");
            }
        });
        colPaciente.setPrefWidth(200);

        TableColumn<Presupuesto, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getFecha() != null ? d.getValue().getFecha().toString() : ""));
        colFecha.setPrefWidth(100);

        TableColumn<Presupuesto, String> colObservaciones = new TableColumn<>("Observaciones");
        colObservaciones.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getObservaciones()));
        colObservaciones.setPrefWidth(300);

        TableColumn<Presupuesto, String> colTotal = new TableColumn<>("Total €");
        colTotal.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f", d.getValue().getTotal())));
        colTotal.setPrefWidth(100);

        tabla.getColumns().addAll(colId, colPaciente, colFecha, colObservaciones, colTotal);
        tabla.setPrefHeight(300);

        return tabla;
    }

    //Cargar data
    private void cargarPresupuestos() {
        try {
            List<Presupuesto> lista = controller.listarTodos();
            listaPresupuestos = FXCollections.observableArrayList(lista);
            listaFiltrada = new FilteredList<>(listaPresupuestos, p -> true);
            tabla.setItems(listaFiltrada);
        } catch (Exception e) {
            mensaje.setText("Error cargando presupuestos");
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
