package vista;

import controller.PresupuestoTratamientoController;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import modelo.PiezaDental;
import modelo.PresupuestoTratamiento;
import util.EstiloBoton;

import java.util.List;

public class PresupuestoTratamientoFormVista {

    private int idPresupuesto;

    private PresupuestoTratamientoController controller = new PresupuestoTratamientoController();

    private TableView<PresupuestoTratamiento> tabla = new TableView<>();

    private ComboBox<PiezaDental> piezaCombo = new ComboBox<>();
    private TextField observacionesField = new TextField();
    private TextField precioField = new TextField();

    private Label mensaje = new Label();

    public PresupuestoTratamientoFormVista(int idPresupuesto) {
        this.idPresupuesto = idPresupuesto;
    }

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Tratamientos del Presupuesto #" + idPresupuesto);

        BorderPane root = new BorderPane();

        root.setCenter(crearTabla());
        root.setBottom(crearFormulario());

        cargarDatos();

        Scene scene = new Scene(root, 700, 450);
        stage.setScene(scene);
        stage.show();
    }

    //Tabla
    private VBox crearTabla() {

        TableColumn<PresupuestoTratamiento, String> colNombre = new TableColumn<>("Tratamiento");
        colNombre.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getNombreTratamiento()));

        TableColumn<PresupuestoTratamiento, String> colPieza = new TableColumn<>("Pieza");
        colPieza.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getPiezaDental().name()));

        TableColumn<PresupuestoTratamiento, String> colPrecio = new TableColumn<>("Precio €");
        colPrecio.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        String.format("%.2f", d.getValue().getPrecioAplicado())));

        TableColumn<PresupuestoTratamiento, String> colObs = new TableColumn<>("Observaciones");
        colObs.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getObservaciones()));

        tabla.getColumns().addAll(colNombre, colPieza, colPrecio, colObs);

        // Cargar datos
        tabla.setRowFactory(tv -> {
            TableRow<PresupuestoTratamiento> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {

                    PresupuestoTratamiento pt = row.getItem();

                    piezaCombo.setValue(pt.getPiezaDental());
                    observacionesField.setText(pt.getObservaciones());
                    precioField.setText(String.valueOf(pt.getPrecioAplicado()));
                }
            });
            return row;
        });

        VBox box = new VBox(10, new Label("Tratamientos:"), tabla);
        box.setPadding(new Insets(10));

        return box;
    }

    // FORMULARIO
    private VBox crearFormulario() {

        piezaCombo.setItems(FXCollections.observableArrayList(PiezaDental.values()));

        observacionesField.setPromptText("Observaciones");
        precioField.setPromptText("Precio");

        Button btnActualizar = new Button("Actualizar");
        EstiloBoton.aplicar(btnActualizar, "#49708f", "#1339d1", "#87bce8");

        Button btnEliminar = new Button("Eliminar");
        EstiloBoton.aplicar(btnEliminar, "#ed8c8c", "#e80c22", "#f2aeb5");

        Button btnLimpiar = new Button("Limpiar");

        btnActualizar.setOnAction(e -> actualizar());
        btnEliminar.setOnAction(e -> eliminar());
        btnLimpiar.setOnAction(e -> limpiar());

        HBox botones = new HBox(10, btnActualizar, btnEliminar, btnLimpiar);

        VBox box = new VBox(10,
                new Label("Pieza:"), piezaCombo,
                new Label("Observaciones:"), observacionesField,
                new Label("Precio:"), precioField,
                botones,
                mensaje
        );

        box.setPadding(new Insets(10));

        return box;
    }

    // Logica

    private void actualizar() {

        PresupuestoTratamiento pt = tabla.getSelectionModel().getSelectedItem();

        if (pt == null) {
            mensaje.setText("Selecciona un tratamiento");
            return;
        }

        if (piezaCombo.getValue() == null) {
            mensaje.setText("Selecciona una pieza");
            return;
        }

        double precio;

        try {
            precio = Double.parseDouble(precioField.getText());
        } catch (Exception e) {
            mensaje.setText("Precio inválido");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar actualización");
        confirm.setContentText("¿Actualizar tratamiento?");

        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try {
                    pt.setPiezaDental(piezaCombo.getValue());
                    pt.setObservaciones(observacionesField.getText());
                    pt.setPrecioAplicado(precio);

                    controller.modificar(pt);

                    mostrarAlerta("Actualizado", "Tratamiento actualizado");
                    cargarDatos();

                } catch (Exception e) {
                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    private void eliminar() {

        PresupuestoTratamiento pt = tabla.getSelectionModel().getSelectedItem();

        if (pt == null) {
            mensaje.setText("Selecciona un tratamiento");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setContentText("¿Eliminar tratamiento: " + pt.getNombreTratamiento() + "?");

        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try {
                    controller.eliminar(pt.getId());

                    mostrarAlerta("Eliminado", "Tratamiento eliminado");
                    cargarDatos();

                } catch (Exception e) {
                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    private void cargarDatos() {
        try {
            List<PresupuestoTratamiento> lista = controller.listarPorPresupuesto(idPresupuesto);
            tabla.setItems(FXCollections.observableArrayList(lista));
        } catch (Exception e) {
            mensaje.setText("Error cargando datos");
        }
    }

    private void limpiar() {
        piezaCombo.setValue(null);
        observacionesField.clear();
        precioField.clear();
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}

