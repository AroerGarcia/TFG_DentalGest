package vista;

import controller.UsuarioController;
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
import modelo.*;
import service.SesionService;
import util.EstiloBoton;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class UsuarioFormVista {

    private String dniOriginal;

    private UsuarioController controller = new UsuarioController();

    private TableView<Usuario> tabla = new TableView<>();

    private TextField nombreField = new TextField();
    private TextField dniField = new TextField();
    private DatePicker fechaNacimientoPicker = new DatePicker();
    private TextField edadField = new TextField();
    private ComboBox<Sexo> sexoCombo = new ComboBox<>();
    private TextField direccionField = new TextField();
    private TextField telefonoField = new TextField();
    private TextField emailField = new TextField();
    private ComboBox<Especialidad> especialidadCombo = new ComboBox<>();
    private ComboBox<Rol> rolCombo = new ComboBox<>();
    private CheckBox activoCheck = new CheckBox("Activo");

    private TextField buscarField = new TextField();

    private Label mensaje = new Label();

    private ObservableList<Usuario> listaUsuarios = FXCollections.observableArrayList();
    private FilteredList<Usuario> listaFiltrada;

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Gestión de Usuarios - (" + SesionService.getUsuario().getNombre() + ")");

        BorderPane root = new BorderPane();

        root.setTop(crearTop(stage, stageAnterior));
        root.setCenter(crearCentro());
        root.setBottom(crearFormulario());




        buscarField.textProperty().addListener((obs, oldVal, newVal) -> {
            listaFiltrada.setPredicate(u -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String f = newVal.toLowerCase();
                if (u.getCodigoUsuario() != null && u.getCodigoUsuario().toLowerCase().contains(f)) return true;
                if (u.getNombre().toLowerCase().contains(f)) return true;
                if (u.getDni().toLowerCase().contains(f)) return true;
                if (u.getFechaNacimiento() != null && u.getFechaNacimiento().toString().contains(f)) return true;
                if (String.valueOf(u.getEdad()).contains(f)) return true;
                if (u.getSexo() != null && u.getSexo().name().toLowerCase().contains(f)) return true;
                if (u.getDireccion().toLowerCase().contains(f)) return true;
                if (u.getTelefono() != null && u.getTelefono().toLowerCase().contains(f)) return true;
                if (u.getEmail().toLowerCase().contains(f)) return true;
                if (u.getEspecialidad() != null && u.getEspecialidad().name().toLowerCase().contains(f)) return true;
                if (u.getRol() != null && u.getRol().name().toLowerCase().contains(f)) return true;
                //if (String.valueOf(u.getActivo()).contains(f)) return true;

                return false;
            });
        });


        cargarUsuarios();


        // Fondo
        StackPane fondo = new StackPane();
        try {

            Image imagen = new Image(getClass().getResource("/imagenes/LogoFondo_Bajo.png").toExternalForm());

            ImageView fondoImg = new ImageView(imagen);

            //Adaptar al tamaño de la ventana
            fondoImg.setPreserveRatio(false);
            fondoImg.fitWidthProperty().bind(stage.widthProperty());
            fondoImg.fitHeightProperty().bind(stage.heightProperty());


            fondo.getChildren().add(fondoImg);


        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen de fondo");
        }

        fondo.getChildren().add(root);


        Scene scene = new Scene(fondo, 1225, 600);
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
            tabla.setItems(listaUsuarios);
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

    private TableView<Usuario> crearTabla() {

        TableColumn<Usuario, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigoUsuario()));

        TableColumn<Usuario, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNombre()));

        TableColumn<Usuario, String> colDni = new TableColumn<>("DNI");
        colDni.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDni()));

        TableColumn<Usuario, String> colFechaNac = new TableColumn<>("Fecha Nac.");
        colFechaNac.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFechaNacimiento() != null ? d.getValue().getFechaNacimiento().toString() : ""));

        TableColumn<Usuario, String> colEdad = new TableColumn<>("Edad");
        colEdad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getEdad())));

        TableColumn<Usuario, String> colSexo = new TableColumn<>("Sexo");
        colSexo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSexo() != null ? d.getValue().getSexo().name() : ""));

        TableColumn<Usuario, String> colDireccion = new TableColumn<>("Dirección");
        colDireccion.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDireccion()));

        TableColumn<Usuario, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTelefono()));

        TableColumn<Usuario, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<Usuario, String> colEspecialidad = new TableColumn<>("Especialidad");
        colEspecialidad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEspecialidad() != null ? d.getValue().getEspecialidad().name() : ""));

        TableColumn<Usuario, String> colRol = new TableColumn<>("Rol");
        colRol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getRol().name()));

        TableColumn<Usuario, String> colUsername = new TableColumn<>("UserName");
        colUsername.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getUsername()));

        TableColumn<Usuario, String> colPassword = new TableColumn<>("Password");
        colPassword.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getPasswordHash()));

        TableColumn<Usuario, String> colActivo = new TableColumn<>("Estado");
        colActivo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getActivo() ? "Activo" : "Inactivo"));


        //tabla.getColumns().addAll(colCodigo, colNombre, colDni, colFechaNac, colEdad, colSexo, colDireccion, colTelefono, colEmail, colEspecialidad, colRol, colUsername, colPassword, colActivo);
        tabla.getColumns().addAll(colCodigo, colNombre, colDni, colFechaNac, colEdad, colSexo, colDireccion, colTelefono, colEmail, colEspecialidad, colRol, colActivo);

        tabla.setRowFactory(tv -> {
            TableRow<Usuario> row = new TableRow<>();

            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {

                    Usuario u = row.getItem();
                    dniOriginal= u.getDni();

                    nombreField.setText(u.getNombre());
                    dniField.setText(u.getDni());
                    fechaNacimientoPicker.setValue(u.getFechaNacimiento());
                    edadField.setText(String.valueOf(u.getEdad()));
                    sexoCombo.setValue(u.getSexo());
                    direccionField.setText(u.getDireccion());
                    telefonoField.setText(u.getTelefono());
                    emailField.setText(u.getEmail());
                    especialidadCombo.setValue(u.getEspecialidad());
                    rolCombo.setValue(u.getRol());
                    activoCheck.setSelected(u.getActivo());
                }
            });

            return row;
        });

        return tabla;
    }


    // FORMULARIO
    private VBox crearFormulario() {

        //ComboBox
        sexoCombo.setItems(FXCollections.observableArrayList(Sexo.values()));
        especialidadCombo.setItems(FXCollections.observableArrayList(Especialidad.values()));

        //Edad
        edadField.setEditable(false);

        //DatePicker
        fechaNacimientoPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int edad = calcularEdad(newVal);
                edadField.setText(String.valueOf(edad));
            }
        });

        rolCombo.setItems(FXCollections.observableArrayList(Rol.values()));

        GridPane form = new GridPane();
        form.setHgap(20);
        form.setVgap(10);

        // Columna izquierda
        form.add(new Label("Nombre"), 0, 0);
        form.add(nombreField, 1, 0);

        form.add(new Label("DNI"), 0, 1);
        form.add(dniField, 1, 1);

        form.add(new Label("Fecha Nacimiento"), 0, 2);
        form.add(fechaNacimientoPicker, 1, 2);

        form.add(new Label("Edad"), 0, 3);
        form.add(edadField, 1, 3);

        form.add(new Label("Sexo"), 0, 4);
        form.add(sexoCombo, 1, 4);


        // Columna derecha
        form.add(new Label("Dirección"), 2, 0);
        form.add(direccionField, 3, 0);

        form.add(new Label("Teléfono"), 2, 1);
        form.add(telefonoField, 3, 1);

        form.add(new Label("Email"), 2, 2);
        form.add(emailField, 3, 2);

        form.add(new Label("Especialidad"), 2, 3);
        form.add(especialidadCombo, 3, 3);

        form.add(new Label("Rol"), 2, 4);
        form.add(rolCombo, 3, 4);

        form.add(activoCheck, 3, 5);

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
            if (confirmarAccion("¿Seguro que quieres guardar este usuario?")) {
                guardar();
            }
        });
        btnActualizar.setOnAction(e -> {
            if (!validarCampos()) return;
            if (confirmarAccion("¿Seguro que quieres actualizar este usuario?")) {
                actualizar();
            }
        });
        btnEliminar.setOnAction(e -> {
            Usuario u = tabla.getSelectionModel().getSelectedItem();

            if (!validarCampos()) return;
            if (u == null) {
                mensaje.setText("Selecciona un usuario");
                return;
            }

            if (confirmarAccion("¿Seguro que quieres eliminar al usuario: " + u.getNombre() + "?")) {
                eliminar();
            }
        });
        btnLimpiar.setOnAction(e -> limpiar());

        HBox botones = new HBox(10, btnGuardar, btnActualizar, btnEliminar, btnLimpiar);

        VBox box = new VBox(10, form, botones, mensaje);
        box.setPadding(new Insets(10));

        return box;
    }



    // Logica
    private void guardar() {

        if (!validarCampos()) return;

        try {

            controller.registrarUsuario(
                    nombreField.getText(),
                    dniField.getText(),
                    fechaNacimientoPicker.getValue(),
                    Integer.parseInt(edadField.getText()),
                    sexoCombo.getValue().name(),
                    direccionField.getText(),
                    telefonoField.getText(),
                    emailField.getText(),
                    especialidadCombo.getValue().name(),
                    rolCombo.getValue().name(),
                    activoCheck.isSelected()
            );

            mensaje.setText("Usuario guardado");
            limpiar();
            cargarUsuarios();

        } catch (Exception e) {
            if (rolCombo.getValue()== null) {
                mostrarAlerta("Fallo", "El rol del usuario es obligatorio");
            }else{
                mensaje.setText("Error: " + e.getMessage());
            }
        }
    }

    private void actualizar() {

        if (!validarCampos()) return;

        try {

            Usuario u = tabla.getSelectionModel().getSelectedItem();

            if (u == null) {
                mensaje.setText("Selecciona un usuario");
                return;
            }

            controller.modificarUsuario(
                    u.getCodigoUsuario(),
                    nombreField.getText(),
                    dniField.getText(),
                    fechaNacimientoPicker.getValue(),
                    Integer.parseInt(edadField.getText()),
                    sexoCombo.getValue().name(),
                    direccionField.getText(),
                    telefonoField.getText(),
                    emailField.getText(),
                    especialidadCombo.getValue().name(),
                    rolCombo.getValue().name(),
                    u.getUsername(),
                    u.getPasswordHash(),
                    activoCheck.isSelected(),
                    dniOriginal
            );

            mensaje.setText("Usuario actualizado");
            limpiar();
            cargarUsuarios();

        } catch (Exception e) {
            mensaje.setText("Error: " + e.getMessage());
        }
    }

    private void eliminar() {

        try {
            Usuario u = tabla.getSelectionModel().getSelectedItem();

            if (u == null) {
                mensaje.setText("Selecciona un usuario");
                return;
            }

            controller.eliminarUsuario(dniField.getText());

            mensaje.setText("Usuario eliminado");
            limpiar();
            cargarUsuarios();

        } catch (Exception e) {
            mensaje.setText("Error: " + e.getMessage());
        }
    }

    private void cargarUsuarios() {

        try {

            List<Usuario> lista = controller.listarTodos();

            listaUsuarios = FXCollections.observableArrayList(lista);

            listaFiltrada = new FilteredList<>(listaUsuarios, p -> true);


            tabla.setItems(listaFiltrada);

        } catch (Exception e) {
            mensaje.setText("Error cargando usuarios");
        }
    }

    private void limpiar() {
        nombreField.clear();
        dniField.clear();
        fechaNacimientoPicker.setValue(null);
        edadField.clear();
        sexoCombo.setValue(null);
        direccionField.clear();
        telefonoField.clear();
        emailField.clear();
        especialidadCombo.setValue(null);
        rolCombo.setValue(null);
        activoCheck.setSelected(false);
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

        nombreField.setStyle("");
        dniField.setStyle("");
        fechaNacimientoPicker.setStyle("");
        edadField.setStyle("");
        sexoCombo.setStyle("");
        rolCombo.setStyle("");
        especialidadCombo.setStyle("");

        if (nombreField.getText()==null || nombreField.getText().isBlank()) {
            nombreField.setStyle("-fx-border-color:red");
            valido = false;
        }

        if (dniField.getText()==null || dniField.getText().isBlank()) {
            dniField.setStyle("-fx-border-color:red");
            valido = false;
        }

        if (fechaNacimientoPicker.getValue() == null) {
            fechaNacimientoPicker.setStyle("-fx-border-color:red");
            valido = false;
        }

//        if (edadField.getText()==null || edadField.getText().isBlank()) {
//            edadField.setStyle("-fx-border-color:red");
//            valido = false;
//        }

        if (sexoCombo.getValue() == null) {
            sexoCombo.setStyle("-fx-border-color:red");
            valido = false;
        }

        if (especialidadCombo.getValue()==null) {
            especialidadCombo.setStyle("-fx-border-color:red");
            valido = false;
        }

        if (rolCombo.getValue()==null) {
            rolCombo.setStyle("-fx-border-color:red");
            valido = false;
        }

        if (!valido) {
            mensaje.setText("Complete los campos obligatorios");
            mostrarAlerta("Faltan datos", "Complete los campos obligatorios");
        }

        //Comprueba edad
        try {
            int edad = Integer.parseInt(edadField.getText());
            if (edad < 0) {
                edadField.setStyle("-fx-border-color:red");
                valido = false;
            }
        } catch (NumberFormatException e) {
            //edadField.setStyle("-fx-border-color:red");
            valido = false;
        }



        return valido;
    }

    //Calcula edad
    public int calcularEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

}