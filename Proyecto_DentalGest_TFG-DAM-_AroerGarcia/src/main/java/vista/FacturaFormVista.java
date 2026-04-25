package vista;

import controller.FacturaController;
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
import modelo.Factura;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;
import service.SesionService;
import util.EstiloBoton;


import java.util.List;

public class FacturaFormVista {

    private FacturaController controller = new FacturaController();
    private PresupuestoController presupuestoController = new PresupuestoController();
    private PresupuestoTratamientoController ptController = new PresupuestoTratamientoController();
    private PacienteController pacienteController = new PacienteController();

    private TableView<Factura> tabla = new TableView<>();

    private TextField buscarField = new TextField();
    private Label mensaje = new Label();

    private ObservableList<Factura> listaFacturas = FXCollections.observableArrayList();
    private FilteredList<Factura> listaFiltrada;

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Facturas - (" + SesionService.getUsuario().getNombre() + ")");

        BorderPane root = new BorderPane();

        root.setTop(crearTop(stage, stageAnterior));
        root.setCenter(crearCentro(stage));

        buscarField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (listaFiltrada == null) return;
            listaFiltrada.setPredicate(f -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String filtro = newVal.toLowerCase();
                if (String.valueOf(f.getId()).contains(filtro)) return true;
                if (String.valueOf(f.getIdPresupuesto()).contains(filtro)) return true;
                if (f.getNombrePaciente() != null && f.getNombrePaciente().toLowerCase().contains(filtro)) return true;
                if (f.getFecha() != null && f.getFecha().toString().contains(filtro)) return true;
                if (f.getEstadoPago() != null && f.getEstadoPago().name().toLowerCase().contains(filtro)) return true;
                if (f.getMetodoPago() != null && f.getMetodoPago().name().toLowerCase().contains(filtro)) return true;
                if (String.valueOf(f.getTotal()).contains(filtro)) return true;
                if (f.getObservaciones() != null && f.getObservaciones().toLowerCase().contains(filtro)) return true;
                return false;
            });
        });

        cargarFacturas();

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

        Scene scene = new Scene(fondo, 1000, 550);
        stage.setScene(scene);
        stage.show();

        stageAnterior.hide();
    }

    //Arriba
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

    //Centro
    private VBox crearCentro(Stage stage) {

        Button btnVerFactura = new Button("Ver Factura");
        EstiloBoton.aplicar(btnVerFactura, "#989c9e", "#a88508", "#e0cf92");

        Button btnEditar = new Button("Editar");
        EstiloBoton.aplicar(btnEditar, "#989c9e", "#a88508", "#e0cf92");

        btnVerFactura.setOnAction(e -> {
            Factura seleccionada = tabla.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una factura primero");
                return;
            }
            try {
                Presupuesto presupuesto = presupuestoController.buscarPorId(seleccionada.getIdPresupuesto());
                List<PresupuestoTratamiento> tratamientos = ptController.listarPorPresupuesto(presupuesto.getId());
                presupuesto.setTratamientos(tratamientos);
                String nombrePaciente = pacienteController.buscarPacientePorId(presupuesto.getIdPaciente()).getNombre();
                new VistaDocumentoFactura(seleccionada, presupuesto, nombrePaciente).mostrar(stage);
            } catch (Exception ex) {
                mostrarAlerta("Error", "No se pudo abrir la factura: " + ex.getMessage());
            }
        });

        btnEditar.setOnAction(e -> {
            Factura seleccionada = tabla.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una factura primero");
                return;
            }
            try {
                Presupuesto presupuesto = presupuestoController.buscarPorId(seleccionada.getIdPresupuesto());
                GestionarFacturaFormVista vista = new GestionarFacturaFormVista(seleccionada, presupuesto);
                Stage nuevaVentana = vista.mostrar(stage);
                nuevaVentana.setOnHidden(event -> cargarFacturas());
            } catch (Exception ex) {
                mostrarAlerta("Error", "No se pudo abrir la factura: " + ex.getMessage());
            }
        });

        HBox botones = new HBox(15, btnVerFactura, btnEditar);
        botones.setPadding(new Insets(10, 0, 0, 0));

        VBox box = new VBox(10, crearTabla(), botones, mensaje);
        box.setPadding(new Insets(10));
        return box;
    }

    //Tabla
    private TableView<Factura> crearTabla() {

        TableColumn<Factura, String> colId = new TableColumn<>("Factura #");
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colId.setPrefWidth(100);

        TableColumn<Factura, String> colPresupuesto = new TableColumn<>("Presupuesto #");
        colPresupuesto.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(d.getValue().getIdPresupuesto())));
        colPresupuesto.setPrefWidth(100);

        TableColumn<Factura, String> colPaciente = new TableColumn<>("Paciente");
        colPaciente.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getNombrePaciente() != null ? d.getValue().getNombrePaciente() : "?"));
        colPaciente.setPrefWidth(150);

        TableColumn<Factura, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getFecha() != null ? d.getValue().getFecha().toString() : ""));
        colFecha.setPrefWidth(100);

        TableColumn<Factura, String> colEstado = new TableColumn<>("Estado Pago");
        colEstado.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getEstadoPago() != null ? d.getValue().getEstadoPago().name() : ""));
        colEstado.setPrefWidth(120);

        TableColumn<Factura, String> colMetodo = new TableColumn<>("Método Pago");
        colMetodo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getMetodoPago() != null ? d.getValue().getMetodoPago().name() : ""));
        colMetodo.setPrefWidth(120);

        TableColumn<Factura, String> colTotal = new TableColumn<>("Total €");
        colTotal.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f", d.getValue().getTotal())));
        colTotal.setPrefWidth(100);

        TableColumn<Factura, String> colObservaciones = new TableColumn<>("Observaciones");
        colObservaciones.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getObservaciones()));
        colObservaciones.setPrefWidth(200);

        tabla.getColumns().addAll(colId, colPresupuesto, colPaciente, colFecha, colEstado, colMetodo, colTotal, colObservaciones);
        tabla.setPrefHeight(300);

        return tabla;
    }

    //Cargar desde BD
    private void cargarFacturas() {
        try {
            List<Factura> lista = controller.listarTodos();

            //Para cada factura incluimos el nombre del paciente para el filtro de busqueda
            for (Factura f : lista) {
                try {
                    Presupuesto p = presupuestoController.buscarPorId(f.getIdPresupuesto());
                    String nombre = pacienteController.buscarPacientePorId(p.getIdPaciente()).getNombre();
                    f.setNombrePaciente(nombre);
                } catch (Exception ignored) {
                    f.setNombrePaciente("?");
                }
            }

            listaFacturas = FXCollections.observableArrayList(lista);
            listaFiltrada = new FilteredList<>(listaFacturas, f -> true);
            tabla.setItems(listaFiltrada);
        } catch (Exception e) {
            mensaje.setText("Error cargando facturas");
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
