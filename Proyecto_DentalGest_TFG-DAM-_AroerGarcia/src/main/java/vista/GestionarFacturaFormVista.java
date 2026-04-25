package vista;

import controller.FacturaController;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.*;
import service.SesionService;
import util.EstiloBoton;
import controller.PacienteController;

public class GestionarFacturaFormVista {

    private final Presupuesto presupuesto;
    private Label lblPaciente = new Label();
    private final Factura facturaExistente; // null si es nueva

    private FacturaController controller = new FacturaController();

    private ComboBox<EstadoPago> estadoCombo = new ComboBox<>();
    private ComboBox<MetodoPago> metodoPagoCombo = new ComboBox<>();
    private TextField observacionesField = new TextField();
    private Label mensaje = new Label();

    private Stage stage;

    // Constructor para CREAR nueva factura desde presupuesto
    public GestionarFacturaFormVista(Presupuesto presupuesto) {
        this.presupuesto = presupuesto;
        this.facturaExistente = null;
    }

    // Constructor para EDITAR factura existente
    public GestionarFacturaFormVista(Factura factura, Presupuesto presupuesto) {
        this.presupuesto = presupuesto;
        this.facturaExistente = factura;
    }

    public Stage mostrar(Stage stageAnterior) {

        stage = new Stage();
        stage.setTitle(facturaExistente == null
                ? "Generar Factura - Presupuesto #" + presupuesto.getId()
                : "Gestionar Factura #" + facturaExistente.getId());
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        BorderPane root = new BorderPane();
        root.setCenter(crearFormulario());

        //Cargar nombre paciente
        try {
            String nombrePaciente = new PacienteController()
                    .buscarPacientePorId(presupuesto.getIdPaciente())
                    .getNombre();
            lblPaciente.setText(nombrePaciente);
        } catch (Exception e) {
            lblPaciente.setText("?");
        }

        if (facturaExistente != null) {
            cargarDatos();
        }

        Scene scene = new Scene(root, 450, 350);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        return stage;
    }

    //Formulario
    private VBox crearFormulario() {

        estadoCombo.setItems(FXCollections.observableArrayList(EstadoPago.values()));
        estadoCombo.setValue(EstadoPago.PENDIENTE);

        metodoPagoCombo.setItems(FXCollections.observableArrayList(MetodoPago.values()));
        metodoPagoCombo.setValue(MetodoPago.EFECTIVO);

        observacionesField.setPromptText("Observaciones (opcional)");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);

        form.add(etiqueta("Presupuesto #:"), 0, 0);
        form.add(new Label(String.valueOf(presupuesto.getId())), 1, 0);

        form.add(etiqueta("Paciente:"), 0, 1);
        form.add(lblPaciente, 1, 1);

        form.add(etiqueta("Total:"), 0, 2);
        Label lblTotal = new Label(String.format("%.2f €", presupuesto.getTotal()));
        lblTotal.setStyle("-fx-font-weight: bold;");
        form.add(lblTotal, 1, 2);

        form.add(etiqueta("Estado pago:"), 0, 3);
        form.add(estadoCombo, 1, 3);

        form.add(etiqueta("Método pago:"), 0, 4);
        form.add(metodoPagoCombo, 1, 4);

        form.add(etiqueta("Observaciones:"), 0, 5);
        form.add(observacionesField, 1, 5);

        Button btnAccion = new Button(facturaExistente == null ? "Generar Factura" : "Actualizar");
        EstiloBoton.aplicar(btnAccion, "#49708f", "#1339d1", "#87bce8");

        Button btnCancelar = new Button("Cancelar");
        EstiloBoton.aplicar(btnCancelar, "#989c9e", "#404242", "#d7dbdb");

        btnAccion.setOnAction(e -> {
            if (facturaExistente == null) guardar();
            else actualizar();
        });
        btnCancelar.setOnAction(e -> stage.close());

        HBox botones;
        if (facturaExistente != null) {

            Button btnEliminar = new Button("Eliminar");
            EstiloBoton.aplicar(btnEliminar, "#ed8c8c", "#e80c22", "#f2aeb5");
            btnEliminar.setOnAction(e -> eliminar());

            if(!SesionService.getUsuario().getRol().equals(Rol.ADMINISTRADOR_A)){

                botones = new HBox(10, btnAccion, btnCancelar);
            }else {

                botones = new HBox(10, btnAccion, btnEliminar, btnCancelar);
            }


        } else {
            botones = new HBox(10, btnAccion, btnCancelar);
        }

        mensaje.setStyle("-fx-text-fill: red;");

        VBox box = new VBox(15, form, botones, mensaje);
        box.setPadding(new Insets(20));
        return box;
    }

    //Cargar datos para edición
    private void cargarDatos() {

        estadoCombo.setValue(facturaExistente.getEstadoPago());
        metodoPagoCombo.setValue(facturaExistente.getMetodoPago());
        observacionesField.setText(facturaExistente.getObservaciones() != null ? facturaExistente.getObservaciones() : "");
    }


    //Lógica
    private void guardar() {

        if (estadoCombo.getValue() == null) {
            mensaje.setText("Selecciona el estado de pago.");
            return;
        }

        if (metodoPagoCombo.getValue() == null) {
            mensaje.setText("Selecciona el método de pago.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar creación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres generar la factura para el presupuesto #"
                + presupuesto.getId() + "?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    Factura f = new Factura(presupuesto.getId(), presupuesto.getTotal());
                    f.setEstadoPago(estadoCombo.getValue());
                    f.setMetodoPago(metodoPagoCombo.getValue());
                    f.setObservaciones(observacionesField.getText());

                    controller.registrar(f);

                    mostrarAlerta("Factura generada", "Factura creada correctamente.");
                    stage.close();

                } catch (Exception e) {
                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    private void actualizar() {

        if (estadoCombo.getValue() == null) {
            mensaje.setText("Selecciona el estado de pago.");
            return;
        }

        if (metodoPagoCombo.getValue() == null) {
            mensaje.setText("Selecciona el método de pago.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar actualización");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres actualizar la factura #"
                + facturaExistente.getId() + "?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    facturaExistente.setEstadoPago(estadoCombo.getValue());
                    facturaExistente.setMetodoPago(metodoPagoCombo.getValue());
                    facturaExistente.setObservaciones(observacionesField.getText());

                    controller.modificar(facturaExistente);

                    mostrarAlerta("Actualizada", "Factura actualizada correctamente.");
                    stage.close();

                } catch (Exception e) {
                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    private void eliminar() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres eliminar la factura #" + facturaExistente.getId() + "?");
        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    controller.eliminar(facturaExistente.getId());
                    mostrarAlerta("Eliminada", "Factura eliminada correctamente.");
                    stage.close();
                } catch (Exception e) {
                    mensaje.setText("Error al eliminar: " + e.getMessage());
                }
            }
        });
    }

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