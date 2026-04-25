package vista;

import controller.CitaController;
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

import controller.PacienteController;
import controller.UsuarioController;
import util.EstiloBoton;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public class CitaFormVista {

    private int idOriginal;

    private PacienteController pacienteController = new PacienteController();
    private UsuarioController usuarioController = new UsuarioController();

    private CitaController controller = new CitaController();

    private TableView<Cita> tabla = new TableView<>();

    private TextField pacienteIdField = new TextField();
    private TextField doctoraIdField = new TextField();

    private DatePicker fechaPicker = new DatePicker();

    // Spinners para hora y minuto
    private Spinner<Integer> horaInicioSpinner = new Spinner<>(0, 23, 8);
    private Spinner<Integer> minutoInicioSpinner = new Spinner<>(0, 55, 0, 5);

    private Spinner<Integer> horaFinSpinner = new Spinner<>(0, 23, 9);
    private Spinner<Integer> minutoFinSpinner = new Spinner<>(0, 55, 0, 5);

    private ComboBox<EstadoCita> estadoCombo = new ComboBox<>();
    private ComboBox<Usuario> filtroDoctora = new ComboBox<>();

    private TextField observacionesField = new TextField();

    private TextField buscarField = new TextField();

    private Label mensaje = new Label();

    private ObservableList<Cita> listaCitas = FXCollections.observableArrayList();
    private FilteredList<Cita> listaFiltrada;

    // Filtros adicionales
    private CheckBox misCitasCheck = new CheckBox("Mis citas");
    private DatePicker filtroFecha = new DatePicker();
    private ComboBox<EstadoCita> filtroEstado = new ComboBox<>();


    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Gestión de Citas - (" + SesionService.getUsuario().getNombre() + ")");


        BorderPane root = new BorderPane();


        root.setTop(crearTop(stage, stageAnterior));
        root.setCenter(crearCentro(stage));
        //root.setBottom(crearFormulario());

        buscarField.textProperty().addListener((obs, oldVal, newVal) -> {

            listaFiltrada.setPredicate(cita -> {

                if (newVal == null || newVal.isEmpty()) {
                    return true;
                }

                String filtro = newVal.toLowerCase();



                if (String.valueOf(cita.getIdPaciente()).contains(filtro)) return true;
                try {
                    String nombrePaciente = pacienteController
                            .buscarPacientePorId(cita.getIdPaciente())
                            .getNombre()
                            .toLowerCase();

                    if (nombrePaciente.contains(filtro)) return true;

                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (String.valueOf(cita.getIdDoctora()).contains(filtro)) return true;
                try {
                    String nombreDoctora = usuarioController
                            .buscarUsuarioPorId(cita.getIdDoctora())
                            .getNombre()
                            .toLowerCase();

                    if (nombreDoctora.contains(filtro)) return true;

                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (cita.getFecha() != null && cita.getFecha().toString().contains(filtro)) return true;
                if (cita.getHoraInicio() != null && cita.getHoraInicio().toString().contains(filtro)) return true;
                if (cita.getHoraFin() != null && cita.getHoraFin().toString().contains(filtro)) return true;
                if (cita.getEstado().name().toLowerCase().contains(filtro)) return true;
                if (cita.getObservaciones().toLowerCase().contains(filtro)) return true;


                return false;

            });

        });


        cargarCitas();
        //if (SesionService.getUsuario().getRol().equals(Rol.DOCTOR_A)) {

        //}

//        if (!SesionService.getUsuario().getRol().equals(Rol.DOCTOR_A)) {
//            misCitasCheck.setSelected(false);
//            filtroFecha.setValue(null);
//            filtroEstado.setValue(null);
//            buscarField.clear();
//        }
//        else {
//            misCitasCheck.setSelected(true);
//            filtroFecha.setValue(LocalDate.now());
//            filtroEstado.setValue(EstadoCita.PROGRAMADA);
//        }

        aplicarFiltros();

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

        Scene scene = new Scene(fondo, 900, 500);

        stage.setScene(scene);
        stage.show();

        stageAnterior.hide();
    }

    // Arriba con filtros
    private VBox crearTop(Stage stage, Stage stageAnterior) {

        Button btnVolver = new Button("Volver");
        EstiloBoton.aplicar(btnVolver, "#989c9e", "#404242", "#d7dbdb");
        btnVolver.setOnAction(e -> {
            stage.close();
            stageAnterior.show();
        });

        // Filtros por defecto
        misCitasCheck.setSelected(true);
        filtroFecha.setValue(LocalDate.now());
        filtroEstado.setValue(EstadoCita.PROGRAMADA);
        filtroDoctora.setValue(null);

//        if (!SesionService.getUsuario().getRol().equals(Rol.DOCTOR_A)) {
//
//            misCitasCheck.setSelected(false);
//            filtroDoctora.setValue(null);
//            filtroFecha.setValue(null);
//            filtroEstado.setValue(null);
//            buscarField.clear();
//            aplicarFiltros();
//        }


        filtroEstado.setItems(FXCollections.observableArrayList(EstadoCita.values()));
        filtroEstado.getItems().add(0, null); // opción para "Todos"

        //Configurar combo doctoras
        filtroDoctora.setCellFactory(cb -> new ListCell<Usuario>() {
            @Override
            protected void updateItem(Usuario item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setText("");
                } else if (item == null) {
                    setText("Todos");
                } else {
                    setText(item.getNombre());
                }
            }
        });

        filtroDoctora.setButtonCell(new ListCell<Usuario>() {
            @Override
            protected void updateItem(Usuario item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setText("");
                } else if (item == null) {
                    setText("Todos");
                } else {
                    setText(item.getNombre());
                }
            }
        });


        try {
            for (Usuario u : usuarioController.listarTodos()) {
                if (u.getRol().name().equals("DOCTOR_A") && u.getActivo()) {
                    filtroDoctora.getItems().add(u);
                }
            }
        } catch (Exception e) {
            System.out.println("Error cargando doctores en filtro");
        }
        filtroDoctora.getItems().add(0, null);
        filtroDoctora.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        Button btnLimpiarFiltros = new Button("Limpiar filtros");
        EstiloBoton.aplicar(btnLimpiarFiltros, "#989c9e", "#404242", "#d7dbdb");
        btnLimpiarFiltros.setOnAction(e -> {
            if(SesionService.getUsuario().getRol().equals(Rol.DOCTOR_A)){
                misCitasCheck.setSelected(true);
            }else {
                misCitasCheck.setSelected(false);
            }

            //misCitasCheck.setSelected(false);
            filtroFecha.setValue(null);
            filtroEstado.setValue(null);
            filtroDoctora.setValue(null);
            buscarField.clear();
            aplicarFiltros();
        });

        // Listener para todos los filtros
        misCitasCheck.selectedProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        filtroFecha.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        filtroEstado.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        filtroDoctora.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        buscarField.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        HBox buscador = new HBox(10, new Label("Buscar:"), buscarField, btnLimpiarFiltros);
        HBox filtros;
        if(SesionService.getUsuario().getRol().equals(Rol.DOCTOR_A)){
             filtros = new HBox(10,  new Label("Fecha:"), filtroFecha, new Label("Estado:"), filtroEstado);
        }else{
            //filtros = new HBox(10, misCitasCheck,  new Label("Doctor/a:"), filtroDoctora, new Label("Fecha:"), filtroFecha, new Label("Estado:"), filtroEstado);
            filtros = new HBox(10,  new Label("Doctor/a:"), filtroDoctora, new Label("Fecha:"), filtroFecha, new Label("Estado:"), filtroEstado);
        }

        //filtros = new HBox(10, misCitasCheck, new Label("Fecha:"), filtroFecha, new Label("Estado:"), filtroEstado);
        VBox top = new VBox(10, btnVolver, buscador, filtros);
        top.setPadding(new Insets(10));
        return top;
    }

    // Metodo que aplica todos los filtros a la lista
    private void aplicarFiltros() {

        if (listaFiltrada == null) return;

        listaFiltrada.setPredicate(cita -> {
            //Filtro "Mis citas"
            if (misCitasCheck.isSelected()) {
                if (cita.getIdDoctora() != SesionService.getUsuario().getId()) {
                    return false;
                }
            }

            //Filtro por fecha
            if (filtroFecha.getValue() != null) {
                if (!cita.getFecha().equals(filtroFecha.getValue())) {
                    return false;
                }
            }

            //Filtro por estado
            if (filtroEstado.getValue() != null) {
                if (!cita.getEstado().equals(filtroEstado.getValue())) {
                    return false;
                }
            }

            //Filtro por doctora
            if (filtroDoctora.getValue() != null) {
                if (cita.getIdDoctora() != filtroDoctora.getValue().getId()) {
                    return false;
                }
            }

            //Buscador
            String texto = buscarField.getText();

            if (texto != null && !texto.isEmpty()) {

                texto = texto.toLowerCase();

                boolean coincide = false;

                if (String.valueOf(cita.getIdPaciente()).contains(texto)) coincide = true;
                if (String.valueOf(cita.getIdDoctora()).contains(texto)) coincide = true;
                if (cita.getEstado().name().toLowerCase().contains(texto)) coincide = true;

                try {
                    String nombrePaciente = pacienteController
                            .buscarPacientePorId(cita.getIdPaciente())
                            .getNombre()
                            .toLowerCase();

                    if (nombrePaciente.contains(texto)) coincide = true;

                } catch (Exception ignored) {}

                if (!coincide) return false;
            }

            return true;
        });
    }



    // Centro
    private VBox crearCentro(Stage stage) {

        Button btnAgregar = new Button("Añadir Tratamiento");
        EstiloBoton.aplicar(btnAgregar, "#989c9e", "#a88508", "#e0cf92");
        Button btnEditarCita = new Button("Editar");
        EstiloBoton.aplicar(btnEditarCita, "#989c9e", "#a88508", "#e0cf92");
        Button btnHistorial = new Button("Ver Historial");
        EstiloBoton.aplicar(btnHistorial, "#989c9e", "#a88508", "#e0cf92");

        btnHistorial.setOnAction(e -> {

            Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona un paciente para ver su historial");
                return;
            }

            try {
                Paciente paciente = pacienteController.buscarPacientePorId(seleccionada.getIdPaciente());

                if (paciente == null) {
                    mostrarAlerta("Error", "No se encontró el paciente de esta cita");
                    return;
                }

                HistorialFormVista vista = new HistorialFormVista(paciente);
                Stage nuevaVentana = vista.mostrar(stage);

                nuevaVentana.setOnHidden(event -> cargarCitas());

            } catch (Exception ex) {
                mostrarAlerta("Error", "No se pudo abrir el historial: " + ex.getMessage());
            }
        });

        btnAgregar.setOnAction(e -> {

            Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una cita primero");
                return;
            }

            int idCita = seleccionada.getIdCita();
            int idPaciente = seleccionada.getIdPaciente(); // ← viene directamente de Cita

            GestionarTratamientoFormVista vista = new GestionarTratamientoFormVista(idCita, idPaciente);
            Stage nuevaVentana = vista.mostrar(stage);

            nuevaVentana.setOnHidden(event -> cargarCitas());
        });

        btnEditarCita.setOnAction(e -> {

            Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mensaje.setText("Selecciona una cita primero");
                mostrarAlerta("Faltan datos", "Seleccione una cita para editar");
                return;
            }
            int idCita= seleccionada.getIdCita();

            // FUTURO:
            // new EditarCitaFormVista(seleccionada).mostrar();
            GestionarCitaFormVista vista = new GestionarCitaFormVista(idCita, "Editar");
            //vista.mostrar(stage);
            Stage nuevaVentana = vista.mostrar(stage);

            nuevaVentana.setOnHidden(event -> cargarCitas());

            mensaje.setText("Abrir cita: " + seleccionada.getIdCita());
        });

        HBox botones;

        //botones = new HBox(10, btnEditarCita, btnHistorial, btnAgregar);
        botones = new HBox(10, btnEditarCita, btnHistorial);
        //botones = new HBox(10, btnEditarCita);


        VBox box = new VBox(10, crearTabla(), botones);
        box.setPadding(new Insets(10));

        return box;
    }

    private TableView<Cita> crearTabla() {

        TableColumn<Cita, String> colPaciente = new TableColumn<>("Paciente ID");
        colPaciente.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getIdPaciente())));

        TableColumn<Cita, String> colNombrePaciente = new TableColumn<>("Paciente");

        colNombrePaciente.setCellValueFactory(data -> {

            try {
                int idPaciente = data.getValue().getIdPaciente();
                String nombre = pacienteController.buscarPacientePorId(idPaciente).getNombre();
                return new javafx.beans.property.SimpleStringProperty(nombre);
            } catch (Exception e) {
                e.printStackTrace();
                return new javafx.beans.property.SimpleStringProperty("?");
            }

        });

        TableColumn<Cita, String> colDoctora = new TableColumn<>("Doctora ID");
        colDoctora.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getIdDoctora())));

        TableColumn<Cita, String> colNombreDoctora = new TableColumn<>("Doctor/a");

        colNombreDoctora.setCellValueFactory(data -> {

            try {
                int idDoctora = data.getValue().getIdDoctora();
                String nombre = usuarioController.buscarUsuarioPorId(idDoctora).getNombre();
                return new javafx.beans.property.SimpleStringProperty(nombre);
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("?");
            }

        });

        TableColumn<Cita, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getFecha().toString()));

        TableColumn<Cita, String> colInicio = new TableColumn<>("Hora Inicio");
        colInicio.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getHoraInicio().toString()));

        TableColumn<Cita, String> colFin = new TableColumn<>("Hora Fin");
        colFin.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getHoraFin().toString()));

        TableColumn<Cita, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getEstado().name()));

        TableColumn<Cita, String> colObservaciones = new TableColumn<>("Observaciones");
        colObservaciones.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getObservaciones()));

        //tabla.getColumns().addAll(colPaciente, colNombrePaciente, colDoctora, colNombreDoctora, colFecha, colInicio, colFin, colEstado, colObservaciones);
        tabla.getColumns().addAll(colNombrePaciente, colNombreDoctora, colFecha, colInicio, colFin, colEstado, colObservaciones);

        tabla.setPrefHeight(250);

        // Doble clic
        tabla.setRowFactory(tv -> {
            TableRow<Cita> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2 && (!row.isEmpty())) {

                    Cita c = row.getItem();
                    idOriginal= c.getIdCita();

                    pacienteIdField.setText(String.valueOf(c.getIdPaciente()));
                    doctoraIdField.setText(String.valueOf(c.getIdDoctora()));
                    fechaPicker.setValue(c.getFecha());
                    horaInicioSpinner.getValueFactory().setValue(c.getHoraInicio().getHour());
                    minutoInicioSpinner.getValueFactory().setValue(c.getHoraInicio().getMinute());
                    horaFinSpinner.getValueFactory().setValue(c.getHoraFin().getHour());
                    minutoFinSpinner.getValueFactory().setValue(c.getHoraFin().getMinute());
                    estadoCombo.setValue(c.getEstado());
                    observacionesField.setText(c.getObservaciones());

                }

            });

            return row;
        });

        return tabla;
    }

    // Formulario
    private VBox crearFormulario() {

        estadoCombo.setItems(FXCollections.observableArrayList(EstadoCita.values()));

        GridPane form = new GridPane();
        form.setVgap(10);
        form.setHgap(10);

        form.add(new Label("Paciente ID"), 0, 0);
        form.add(pacienteIdField, 1, 0);

        form.add(new Label("Doctora ID"), 0, 1);
        form.add(doctoraIdField, 1, 1);

        form.add(new Label("Fecha"), 0, 2);
        form.add(fechaPicker, 1, 2);

        // Hora Inicio
        HBox inicioBox = new HBox(5, horaInicioSpinner, new Label(":"), minutoInicioSpinner);
        form.add(new Label("Hora Inicio"), 0, 3);
        form.add(inicioBox, 1, 3);

        // Hora Fin
        HBox finBox = new HBox(5, horaFinSpinner, new Label(":"), minutoFinSpinner);
        form.add(new Label("Hora Fin"), 0, 4);
        form.add(finBox, 1, 4);

        form.add(new Label("Estado"), 2, 0);
        form.add(estadoCombo, 3, 0);

        form.add(new Label("Observaciones"), 2, 1);
        form.add(observacionesField, 3, 1);

        Button btnGuardar = new Button("Guardar");
        Button btnActualizar = new Button("Actualizar");
        Button btnEliminar = new Button("Eliminar");
        Button btnLimpiar = new Button("Limpiar");

        btnGuardar.setOnAction(e -> guardarCita());
        btnActualizar.setOnAction(e -> actualizarCita());
        btnEliminar.setOnAction(e -> eliminarCita());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(10, btnGuardar, btnActualizar, btnEliminar, btnLimpiar);

        VBox box = new VBox(10, form, botones, mensaje);
        box.setPadding(new Insets(10));

        return box;
    }



    //Logica
    private void guardarCita() {

        try {

            controller.registrarCita(
                    Integer.parseInt(pacienteIdField.getText()),
                    Integer.parseInt(doctoraIdField.getText()),
                    fechaPicker.getValue(),
                    LocalTime.of(horaInicioSpinner.getValue(), minutoInicioSpinner.getValue()),
                    LocalTime.of(horaFinSpinner.getValue(), minutoFinSpinner.getValue()),
                    estadoCombo.getValue().name(),
                    observacionesField.getText()
            );

            mensaje.setText("Cita guardada");

            limpiarFormulario();
            cargarCitas();

        } catch (Exception e) {

            mensaje.setText("Error: " + e.getMessage());

        }
    }

    private void actualizarCita() {

        Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mensaje.setText("Seleccione una cita");
            return;
        }

        try {

            controller.modificarCita(
                    seleccionada.getIdCita(),
                    Integer.parseInt(pacienteIdField.getText()),
                    Integer.parseInt(doctoraIdField.getText()),
                    fechaPicker.getValue(),
                    LocalTime.of(horaInicioSpinner.getValue(), minutoInicioSpinner.getValue()),
                    LocalTime.of(horaFinSpinner.getValue(), minutoFinSpinner.getValue()),
                    estadoCombo.getValue().name(),
                    observacionesField.getText()
            );

            mensaje.setText("Cita actualizada");

            limpiarFormulario();
            cargarCitas();

        } catch (Exception e) {

            mensaje.setText("Error: " + e.getMessage());

        }
    }

    private void eliminarCita() {

        Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mensaje.setText("Seleccione una cita");
            return;
        }

        try {

            controller.eliminarCita(seleccionada.getIdCita());

            mensaje.setText("Cita eliminada");

            limpiarFormulario();
            cargarCitas();

        } catch (Exception e) {

            mensaje.setText("Error: " + e.getMessage());

        }
    }

    private void cargarCitas() {

        try {

            List<Cita> lista = controller.listarCitas();

            listaCitas = FXCollections.observableArrayList(lista);

            listaFiltrada = new FilteredList<>(listaCitas, p -> true);

            tabla.setItems(listaFiltrada);

        } catch (Exception e) {

            mensaje.setText("Error cargando citas");

        }
    }

    private void limpiarFormulario() {

        pacienteIdField.clear();
        doctoraIdField.clear();
        fechaPicker.setValue(null);
        horaInicioSpinner.getValueFactory().setValue(8);
        minutoInicioSpinner.getValueFactory().setValue(0);
        horaFinSpinner.getValueFactory().setValue(9);
        minutoFinSpinner.getValueFactory().setValue(0);
        estadoCombo.setValue(null);
        observacionesField.clear();

    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}