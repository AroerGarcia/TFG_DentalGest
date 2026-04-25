package vista;

import controller.TratamientoController;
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
import modelo.Rol;
import modelo.Tratamiento;
import modelo.Usuario;
import service.SesionService;
import util.EstiloBoton;

import java.util.List;

public class TratamientoFormVista {

    private String nombreOriginal;

    private TratamientoController controller = new TratamientoController();

    private TableView<Tratamiento> tabla = new TableView<>();

    private TextField nombreField = new TextField();
    private TextField descripcionField = new TextField();
    private TextField precioField = new TextField();

    private TextField buscarField = new TextField();

    private Label mensaje = new Label();

    private ObservableList<Tratamiento> listaTratamientos = FXCollections.observableArrayList();
    private FilteredList<Tratamiento> listaFiltrada;

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Gestión de Tratamientos - (" + SesionService.getUsuario().getNombre() + ")");

        BorderPane root = new BorderPane();

        root.setTop(crearTop(stage, stageAnterior));
        root.setCenter(crearCentro());
        root.setBottom(crearFormulario());

        buscarField.textProperty().addListener((obs, oldVal, newVal) -> {

            listaFiltrada.setPredicate(t -> {

                if (newVal == null || newVal.isEmpty()) return true;

                String f = newVal.toLowerCase();

                return t.getNombre().toLowerCase().contains(f)
                        || t.getDescripcion().toLowerCase().contains(f)
                        || String.valueOf(t.getPrecio()).contains(f);
            });
        });

        cargarTratamientos();

        // Fondo
        StackPane fondo = new StackPane();
        try {
            Image imagen = new Image(getClass().getResource("/imagenes/LogoFondo_Bajo.png").toExternalForm());

            ImageView fondoImg = new ImageView(imagen);

            //Adaptar al tamaño de la ventana
            fondoImg.setPreserveRatio(false);
            fondoImg.fitWidthProperty().bind(stage.widthProperty());
            fondoImg.fitHeightProperty().bind(stage.heightProperty());

            root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            // fondoImg.setOpacity(0.3);

            fondo.getChildren().add(fondoImg);

        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen de fondo");
        }

        fondo.getChildren().add(root);

        Scene scene = new Scene(fondo, 800, 500);
        stage.setScene(scene);
        stage.show();

        stageAnterior.hide();
    }

    // Arriba
    private VBox crearTop(Stage stage, Stage stageAnterior) {

        Button btnVolver = new Button("Volver");
        EstiloBoton.aplicar(btnVolver, "#989c9e", "#404242", "#d7dbdb");

        btnVolver.setOnAction(e -> {
            stage.close();
            stageAnterior.show();
        });

        Button btnLimpiar = new Button("Limpiar");
        EstiloBoton.aplicar(btnLimpiar, "#989c9e", "#404242", "#d7dbdb");
        btnLimpiar.setOnAction(e -> {
            buscarField.clear();
            tabla.setItems(listaTratamientos);
        });

        HBox buscador = new HBox(10, new Label("Buscar:"), buscarField, btnLimpiar);

        VBox top = new VBox(10, btnVolver, buscador);
        top.setPadding(new Insets(10));

        return top;
    }

    // CENTRO
    private VBox crearCentro() {

        VBox box = new VBox(10, crearTabla());
        box.setPadding(new Insets(10));

        return box;
    }

    private TableView<Tratamiento> crearTabla() {

        TableColumn<Tratamiento, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNombre()));

        TableColumn<Tratamiento, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDescripcion()));

        TableColumn<Tratamiento, String> colPrecio = new TableColumn<>("Precio €");
        colPrecio.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", d.getValue().getPrecio())));

        tabla.getColumns().addAll(colNombre, colDescripcion, colPrecio);

        tabla.setRowFactory(tv -> {
            TableRow<Tratamiento> row = new TableRow<>();

            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {

                    Tratamiento t = row.getItem();
                    nombreOriginal = t.getNombre();

                    nombreField.setText(t.getNombre());
                    descripcionField.setText(t.getDescripcion());
                    precioField.setText(String.valueOf(t.getPrecio()));
                }
            });

            return row;
        });

        return tabla;
    }

    // FORMULARIO
    private VBox crearFormulario() {

        GridPane form = new GridPane();
        form.setHgap(20);
        form.setVgap(10);

        form.add(new Label("Nombre"), 0, 0);
        form.add(nombreField, 1, 0);

        form.add(new Label("Descripción"), 0, 1);
        form.add(descripcionField, 1, 1);

        form.add(new Label("Precio"), 0, 2);
        form.add(precioField, 1, 2);

        Button btnGuardar = new Button("Guardar");
        EstiloBoton.aplicar(btnGuardar, "#5c8a5f", "#0db520", "#abe0ae");
        Button btnActualizar = new Button("Actualizar");
        EstiloBoton.aplicar(btnActualizar, "#49708f", "#1339d1", "#87bce8");
        Button btnEliminar = new Button("Eliminar");
        EstiloBoton.aplicar(btnEliminar, "#ed8c8c", "#e80c22", "#f2aeb5");
        Button btnLimpiar = new Button("Limpiar");
        EstiloBoton.aplicar(btnLimpiar, "#989c9e", "#404242", "#d7dbdb");

        btnGuardar.setOnAction(e -> {
            if (!validarCampos()) return;
            if (confirmarAccion("¿Seguro que quieres guardar este tratamiento?")) {
                guardar();
            }
        });
        btnActualizar.setOnAction(e -> {
            if (!validarCampos()) return;
            if (confirmarAccion("¿Seguro que quieres actualizar este tratamiento?")) {
                actualizar();
            }
        });
        btnEliminar.setOnAction(e -> {
            if (!validarCampos()) return;
            Tratamiento t = tabla.getSelectionModel().getSelectedItem();

            if (t == null) {
                mensaje.setText("Selecciona un tratamiento");
                return;
            }

            if (confirmarAccion("¿Seguro que quieres eliminar el tratamiento: " + t.getNombre() + "?")) {
                eliminar();
            }
        });
        btnLimpiar.setOnAction(e -> limpiar());

        HBox botones;
        if(!SesionService.getUsuario().getRol().equals(Rol.ADMINISTRADOR_A)){
            botones = new HBox(10, btnGuardar, btnActualizar, btnLimpiar);
        }else {
            botones = new HBox(10, btnGuardar, btnActualizar, btnEliminar, btnLimpiar);
        }

        VBox box = new VBox(10, form, botones, mensaje);
        box.setPadding(new Insets(10));

        return box;
    }

    // LÓGICA
    private void guardar() {

        if (!validarCampos()) return;

        try {

            controller.registrarTratamiento(
                    nombreField.getText(),
                    descripcionField.getText(),
                    Double.parseDouble(precioField.getText())
            );

            mensaje.setText("Tratamiento guardado");
            limpiar();
            cargarTratamientos();

        } catch (Exception e) {
            if (nombreField.getText()== null) {
                mostrarAlerta("Fallo", "El nombre del tratamiento es obligatorio");
            }else{
                //mensaje.setText("Error: " + e.getMessage());
                mensaje.setText("Error en el precio");
                mostrarAlerta("Error en el precio", "El precio del tratamiento debe ser un número positivo");
            }

        }
    }

    private void actualizar() {

        if (!validarCampos()) return;

        Tratamiento t= tabla.getSelectionModel().getSelectedItem();
        if(t==null){
            mensaje.setText("Selecciona un tratamiento");
            return;
        }

        try {

            controller.modificarTratamiento(
                    nombreField.getText(),
                    descripcionField.getText(),
                    Double.parseDouble(precioField.getText()),
                    nombreOriginal
            );

            mensaje.setText("Tratamiento actualizado");
            limpiar();
            cargarTratamientos();

        } catch (Exception e) {
            mensaje.setText("Error: " + e.getMessage());
        }
    }

    private void eliminar() {

        try {
            Tratamiento t= tabla.getSelectionModel().getSelectedItem();
            if(t==null){
                mensaje.setText("Selecciona un tratamiento");
                return;
            }

            controller.eliminarTratamiento(nombreField.getText());

            mensaje.setText("Tratamiento eliminado");
            limpiar();
            cargarTratamientos();

        } catch (Exception e) {
            mensaje.setText("Error: " + e.getMessage());
        }
    }

    private void cargarTratamientos() {

        try {

            List<Tratamiento> listaDB = controller.listarTodos();

            listaTratamientos = FXCollections.observableArrayList(listaDB);
            listaFiltrada = new FilteredList<>(listaTratamientos, p -> true);

            tabla.setItems(listaFiltrada);

        } catch (Exception e) {
            mensaje.setText("Error cargando tratamientos");
        }
    }

    private void limpiar() {
        nombreField.clear();
        descripcionField.clear();
        precioField.clear();

        nombreField.setStyle("");
        precioField.setStyle("");
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private boolean confirmarAccion(String mensaje) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmación");
        confirm.setHeaderText(null);
        confirm.setContentText(mensaje);

        return confirm.showAndWait()
                .filter(respuesta -> respuesta == ButtonType.OK)
                .isPresent();
    }

    private boolean validarCampos() {

        boolean valido = true;

        int bandera=0;

        nombreField.setStyle("");
        precioField.setStyle("");

        if (nombreField.getText().isBlank() || nombreField.getText()==null) {
            nombreField.setStyle("-fx-border-color:red");
            mostrarAlerta("Fallo", "El nombre del tratamiento es obligatorio");
            bandera+=1;
            valido = false;
        }



        double precio;

        try {
            precio = Double.parseDouble(precioField.getText());
            if(precio<0){
                precioField.setStyle("-fx-border-color:red");

                bandera+=2;
                //valido = false;
            }
        } catch (NumberFormatException e) {
            //mostrarAlerta("Error", "El precio debe ser un número válido");
            precioField.setStyle("-fx-border-color:red");
            mostrarAlerta("Error en el precio", "El precio del tratamiento debe ser un número positivo");
            bandera+=2;
            valido = false;
        }

        if (!valido) {
            if(bandera==1){
                mensaje.setText("Complete el campo obligatorio");
                mostrarAlerta("Faltan datos", "Complete el campo obligatorio");
            } else if (bandera==2) {
                mensaje.setText("Error en el precio");
                mostrarAlerta("Faltan datos", "Error en el precio");
            }else {
                mensaje.setText("Complete los campos correctamente");
                mostrarAlerta("Faltan datos", "Complete los campos correctamente");
            }
        }

        return valido;
    }
}