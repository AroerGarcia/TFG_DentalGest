package vista;

import controller.PacienteController;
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
import modelo.Paciente;
import modelo.Rol;
import modelo.Sexo;
import modelo.Usuario;
import service.SesionService;
import util.EstiloBoton;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class PacienteFormVista {

    private String dniOriginal;

    private PacienteController controller = new PacienteController();

    private TableView<Paciente> tabla = new TableView<>();

    private TextField nombreField = new TextField();
    private TextField dniField = new TextField();
    private DatePicker fechaNacimientoPicker = new DatePicker();
    private TextField edadField = new TextField();
    private ComboBox<Sexo> sexoCombo = new ComboBox<>();
    private TextField alergiasField = new TextField();
    private TextField telefonoField = new TextField();
    private TextField emailField = new TextField();

    private TextField buscarField = new TextField();

    private Label mensaje = new Label();

    private ObservableList<Paciente> listaPacientes = FXCollections.observableArrayList();
    private FilteredList<Paciente> listaFiltrada;

    private Rol rolUsuario;

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Gestión de Pacientes - (" + SesionService.getUsuario().getNombre() + ")");

        this.rolUsuario=SesionService.getUsuario().getRol();

        BorderPane root = new BorderPane();

        root.setTop(crearTop(stage, stageAnterior));
        root.setCenter(crearCentro(stage));
        if(!rolUsuario.equals(Rol.DOCTOR_A)){
            root.setBottom(crearFormulario());
        }

        buscarField.textProperty().addListener((obs, oldVal, newVal) -> {

            listaFiltrada.setPredicate(paciente -> {

                if (newVal == null || newVal.isEmpty()) {
                    return true;
                }

                String filtro = newVal.toLowerCase();

                if (paciente.getCodigoPaciente() != null && paciente.getCodigoPaciente().toLowerCase().contains(filtro)) return true;
                if (paciente.getNombre().toLowerCase().contains(filtro)) return true;
                if (paciente.getDni().toLowerCase().contains(filtro)) return true;
                if (paciente.getFechaNacimiento() != null && paciente.getFechaNacimiento().toString().contains(filtro)) return true;
                if (String.valueOf(paciente.getEdad()).contains(filtro)) return true;
                if (paciente.getSexo() != null && paciente.getSexo().name().toLowerCase().contains(filtro)) return true;
                if (paciente.getAlergias() != null && paciente.getAlergias().toLowerCase().contains(filtro)) return true;
                if (paciente.getTelefono().toLowerCase().contains(filtro)) return true;
                if (paciente.getEmail().toLowerCase().contains(filtro)) return true;

                return false;

            });

        });



        cargarPacientes();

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

        //Scene scene = new Scene(fondo, 750, 550);
        Scene scene = new Scene(fondo, 900, 600);

        stage.setScene(scene);
        stage.show();

        stageAnterior.hide(); //Ocultamos  la vista anterior
    }


    // Arriba
    private VBox crearTop(Stage stage, Stage stageAnterior) {

        Button btnVolver = new Button("Volver");
        EstiloBoton.aplicar(btnVolver, "#989c9e", "#404242", "#d7dbdb");

        btnVolver.setOnAction(e -> {
            stage.close();
            stageAnterior.show(); //Mostramos la vista anterior

        });

        Button btnLimpiarBusqueda = new Button("Limpiar");
        EstiloBoton.aplicar(btnLimpiarBusqueda, "#989c9e", "#404242", "#d7dbdb");

        btnLimpiarBusqueda.setOnAction(e -> {
            buscarField.clear();
            tabla.setItems(listaPacientes);
        });

        HBox buscador = new HBox(10,
                new Label("Buscar:"),
                buscarField,
                btnLimpiarBusqueda
        );

        VBox top = new VBox(10, btnVolver, buscador);
        top.setPadding(new Insets(10));

        return top;
    }


    // Centro
    private VBox crearCentro(Stage stage) {

        Button btnHistorial = new Button("Ver Historial");
        EstiloBoton.aplicar(btnHistorial, "#989c9e", "#a88508", "#e0cf92");
        Button btnCrearCita = new Button("Nueva Cita");
        EstiloBoton.aplicar(btnCrearCita, "#989c9e", "#a88508", "#e0cf92");
        btnCrearCita.setOnAction(e -> {
            System.out.println("Abrir formulario de cita");
            Paciente seleccionado = tabla.getSelectionModel().getSelectedItem();


            if (seleccionado== null) {
                mensaje.setText("Selecciona un paciente para establecer una cita");
                mostrarAlerta("Faltan datos", "Selecciona un paciente para establecer una cita");
                return;
            }
            String idPaciente= seleccionado.getDni();

            // FUTURO:
            // new EditarCitaFormVista(seleccionada).mostrar();
            GestionarCitaFormVista vista = new GestionarCitaFormVista(idPaciente, "Nueva");
            //System.out.println(idPaciente);
            //vista.mostrar(stage);
            Stage nuevaVentana = vista.mostrar(stage);

            nuevaVentana.setOnHidden(event -> cargarPacientes());

            mensaje.setText("Abrir historial de: " + seleccionado.getNombre());

        });

        btnHistorial.setOnAction(e -> {

            Paciente seleccionado = tabla.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                mensaje.setText("Selecciona un paciente primero");
                mostrarAlerta("Faltan datos", "Selecciona un paciente para ver su historial");
                return;
            }

            // FUTURO:
            // new HistorialFormVista(seleccionado).mostrar();
            HistorialFormVista vista = new HistorialFormVista(seleccionado);
            //vista.mostrar(stage);
            Stage nuevaVentana = vista.mostrar(stage);

            nuevaVentana.setOnHidden(event -> cargarPacientes());

            mensaje.setText("Abrir historial de: " + seleccionado.getNombre());
        });

        HBox boxh;
        VBox box;

        if(!rolUsuario.equals(Rol.DOCTOR_A)){
            boxh = new HBox(20, btnCrearCita, btnHistorial);
            box = new VBox(10, crearTabla(), boxh);
        }else {
            boxh = new HBox(20,  btnHistorial);
            box = new VBox(10, crearTabla(), boxh);
        }

        box.setPadding(new Insets(10));

        return box;
    }

    private TableView<Paciente> crearTabla() {

        TableColumn<Paciente, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCodigoPaciente()));

        TableColumn<Paciente, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));

        TableColumn<Paciente, String> colDni = new TableColumn<>("DNI");
        colDni.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDni()));

        TableColumn<Paciente, String> colFechaNac = new TableColumn<>("Fecha Nac.");
        colFechaNac.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getFechaNacimiento() != null ? d.getValue().getFechaNacimiento().toString() : ""));

        TableColumn<Paciente, String> colEdad = new TableColumn<>("Edad");
        colEdad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getEdad())));

        TableColumn<Paciente, String> colSexo = new TableColumn<>("Sexo");
        colSexo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSexo() != null ? d.getValue().getSexo().name() : ""));

        TableColumn<Paciente, String> colAlergia = new TableColumn<>("Alergia");
        colAlergia.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAlergias()));

        TableColumn<Paciente, String> colTelefono = new TableColumn<>("Teléfono");
        colTelefono.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTelefono()));

        TableColumn<Paciente, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getEmail()));

        tabla.getColumns().addAll(colCodigo, colNombre, colDni, colFechaNac, colEdad, colSexo, colAlergia, colTelefono, colEmail);

        tabla.setPrefHeight(300);

        // Doble clic
        tabla.setRowFactory(tv -> {
            TableRow<Paciente> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2 && (!row.isEmpty())) {

                    Paciente p = row.getItem();
                    dniOriginal= p.getDni();

                    nombreField.setText(p.getNombre());
                    dniField.setText(p.getDni());
                    fechaNacimientoPicker.setValue(p.getFechaNacimiento());
                    edadField.setText(String.valueOf(p.getEdad()));
                    sexoCombo.setValue(p.getSexo());
                    alergiasField.setText(p.getAlergias());
                    telefonoField.setText(p.getTelefono());
                    emailField.setText(p.getEmail());

                }

            });

            return row;
        });

        return tabla;
    }

    private VBox crearFormulario() {

        //ComboBox
        sexoCombo.setItems(FXCollections.observableArrayList(Sexo.values()));

        //Edad
        //edadField.setEditable(false);

        //DatePicker
        fechaNacimientoPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int edad = calcularEdad(newVal);
                edadField.setText(String.valueOf(edad));
            }
        });

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);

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
        form.add(new Label("Alergias"), 2, 0);
        form.add(alergiasField, 3, 0);

        form.add(new Label("Teléfono"), 2, 1);
        form.add(telefonoField, 3, 1);

        form.add(new Label("Email"), 2, 2);
        form.add(emailField, 3, 2);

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
            if (confirmarAccion("¿Seguro que quieres guardar este paciente?")) {
                guardarPaciente();
            }
        });
        btnActualizar.setOnAction(e -> {
            if (!validarCampos()) return;
            if (confirmarAccion("¿Seguro que quieres actualizar este paciente?")) {
                actualizarPaciente();
            }
        });
        btnEliminar.setOnAction(e -> {
            Paciente p = tabla.getSelectionModel().getSelectedItem();

            if (!validarCampos()) return;
            if (p == null) {
                mensaje.setText("Selecciona un paciente");
                return;
            }

            if (confirmarAccion("¿Seguro que quieres eliminar al paciente: " + p.getNombre() + "?")) {
                eliminarPaciente();
            }
        });
        btnLimpiar.setOnAction(e -> limpiarFormulario());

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



    // Logica
    //Guardar paciente
    private void guardarPaciente() {

        if (!validarCampos()) return;

        try {

            controller.registrarPaciente(
                    nombreField.getText(),
                    dniField.getText(),
                    fechaNacimientoPicker.getValue(),
                    Integer.parseInt(edadField.getText()),
                    sexoCombo.getValue().name(),
                    alergiasField.getText(),
                    telefonoField.getText(),
                    emailField.getText()
            );

            mensaje.setText("Paciente guardado correctamente");

            limpiarFormulario();
            cargarPacientes();

        } catch (Exception e) {

            mensaje.setText("Error: " + e.getMessage());

        }

    }
    //Actualizar paciente
    private void actualizarPaciente() {

        if (!validarCampos()) return;

        try {

            Paciente seleccionado = tabla.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                mensaje.setText("Seleccione un paciente en la tabla");
                return;
            }

            controller.modificarPaciente(

                    seleccionado.getCodigoPaciente(),
                    nombreField.getText(),
                    dniField.getText(),
                    fechaNacimientoPicker.getValue(),
                    Integer.parseInt(edadField.getText()),
                    sexoCombo.getValue().name(),
                    alergiasField.getText(),
                    telefonoField.getText(),
                    emailField.getText(),
                    dniOriginal
            );

            mensaje.setText("Paciente actualizado");

            limpiarFormulario();
            cargarPacientes();

        } catch (Exception e) {

            mensaje.setText("Error: " + e.getMessage());

        }

    }

    //Eliminar paciente
    private void eliminarPaciente() {

        try {

            controller.eliminarPaciente(dniField.getText());

            mensaje.setText("Paciente eliminado");

            limpiarFormulario();
            cargarPacientes();

        } catch (Exception e) {

            mensaje.setText("Error: " + e.getMessage());

        }

    }

    //Cargar data
    private void cargarPacientes() {

        try {

            List<Paciente> lista = controller.listarTodos();

            listaPacientes = FXCollections.observableArrayList(lista);

            listaFiltrada = new FilteredList<>(listaPacientes, p -> true);


            tabla.setItems(listaFiltrada);

        } catch (Exception e) {

            mensaje.setText("Error cargando pacientes");

        }

    }

    private void limpiarFormulario() {

        nombreField.clear();
        dniField.clear();
        fechaNacimientoPicker.setValue(null);
        edadField.clear();
        sexoCombo.setValue(null);
        alergiasField.clear();
        telefonoField.clear();
        emailField.clear();

        nombreField.setStyle("");
        dniField.setStyle("");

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

    //Validar datos
    private boolean validarCampos() {

        boolean valido = true;

        nombreField.setStyle("");
        dniField.setStyle("");
        fechaNacimientoPicker.setStyle("");
        edadField.setStyle("");
        sexoCombo.setStyle("");

        if (nombreField.getText().isBlank()) {
            nombreField.setStyle("-fx-border-color:red");
            valido = false;
        }

        if (dniField.getText().isBlank()) {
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

        if (!valido) {
            mensaje.setText("Complete los campos obligatorios");
            mostrarAlerta("Faltan datos", "Complete los campos obligatorios");
        }

        //Comprueba edad
        try {
            int edad = Integer.parseInt(edadField.getText());
            if (edad < 0) {
                edadField.setStyle("-fx-border-color:red");
                mensaje.setText("Complete el campo obligatorio");
                mostrarAlerta("Faltan datos", "Complete el campo obligatorio");
                valido = false;
            }
        } catch (NumberFormatException e) {
            edadField.setStyle("-fx-border-color:red");
            mensaje.setText("Complete el campo obligatorio");
            mostrarAlerta("Faltan datos", "Complete el campo obligatorio");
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