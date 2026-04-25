package vista;

import controller.CitaController;
import controller.PacienteController;
import controller.UsuarioController;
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

import java.time.LocalDate;
import java.time.LocalTime;

public class GestionarCitaFormVista {


    private CitaController controller = new CitaController();

    private TextField pacienteIdField = new TextField();
    private Label pacienteNombreLabel = new Label(); //Mostramos el nombre del paciente

    private TextField doctoraIdField = new TextField();
    private ComboBox<Usuario> doctoraCombo = new ComboBox<>(); //Mostramos el nombre de la doctora

    private DatePicker fechaPicker = new DatePicker();

    private Spinner<Integer> horaInicioSpinner = new Spinner<>(0, 23, 8);
    private Spinner<Integer> minutoInicioSpinner = new Spinner<>(0, 55, 0, 5);

    private Spinner<Integer> horaFinSpinner = new Spinner<>(0, 23, 9);
    private Spinner<Integer> minutoFinSpinner = new Spinner<>(0, 55, 0, 5);

    private ComboBox<EstadoCita> estadoCombo = new ComboBox<>();

    private TextField observacionesField = new TextField();

    private Label mensaje = new Label();

    private String banderaModo;

    private Stage stage;


    private PacienteController pacienteController = new PacienteController();
    private UsuarioController usuarioController = new UsuarioController();

    private Rol rolUsuario;

    private Cita cita;
    //private int idPaciente;
    private Paciente paciente;

    public GestionarCitaFormVista(int identificador, String banderaModo) {
        this.stage = new Stage();
            try {
                this.cita = controller.buscarCita(identificador);
                System.out.println(cita.getIdCita());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            this.banderaModo=banderaModo;
            this.rolUsuario= SesionService.getUsuario().getRol();
    }

    public GestionarCitaFormVista(String identificador, String banderaModo) {
        this.stage = new Stage();
            try {
                this.paciente = pacienteController.buscarPaciente(identificador);
                System.out.println(paciente.getIdPaciente());
                this.cita = controller.buscarCita(paciente.getIdPaciente());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            this.banderaModo=banderaModo;
            this.rolUsuario= SesionService.getUsuario().getRol();
    }



    public Stage  mostrar(Stage stageAnterior) {

        //this.stage = new Stage();
        //stage.setTitle("Editar / Crear Cita");

        //Bloqueamos la ventana anterior
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        //Cargamos los doctores activos
        configurarComboDoctores();
        cargarDoctores();

        BorderPane root = new BorderPane();

        root.setCenter(crearFormulario());
        root.setBottom(mensaje);



        if (banderaModo.equals("Editar")) {
            stage.setTitle("Editar cita");
            cargarDatos();
        }else{
            stage.setTitle("Crear nueva cita");
            cargarDatos();
        }

        Scene scene = new Scene(root, 600, 300);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        return stage;
    }

    //Formulario
    private VBox crearFormulario() {

        estadoCombo.setItems(FXCollections.observableArrayList(EstadoCita.values()));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Paciente :"), 0, 0);
        form.add(pacienteNombreLabel, 1, 0);

        //form.add(pacienteIdField, 2, 0);
        pacienteIdField.setEditable(false);
        pacienteIdField.setDisable(true);


        form.add(new Label("Doctora :"), 0, 1);
        form.add(doctoraCombo, 1, 1);

        //form.add(doctoraIdField, 2, 1);
        doctoraIdField.setEditable(false);
        doctoraIdField.setDisable(true);


        form.add(new Label("Fecha"), 0, 2);
        form.add(fechaPicker, 1, 2);

        HBox inicioBox = new HBox(5, horaInicioSpinner, new Label(":"), minutoInicioSpinner);
        form.add(new Label("Hora Inicio"), 0, 3);
        form.add(inicioBox, 1, 3);

        HBox finBox = new HBox(5, horaFinSpinner, new Label(":"), minutoFinSpinner);
        form.add(new Label("Hora Fin"), 0, 4);
        form.add(finBox, 1, 4);

        form.add(new Label("Observaciones"), 0, 5);
        form.add(observacionesField, 1, 5);

        form.add(new Label("Estado"), 0, 6);
        form.add(estadoCombo, 1, 6);

        Button btnGuardar = new Button("Guardar");
        EstiloBoton.aplicar(btnGuardar, "#5c8a5f", "#0db520", "#abe0ae");
        Button btnActualizar = new Button("Actualizar");
        EstiloBoton.aplicar(btnActualizar, "#49708f", "#1339d1", "#87bce8");
        Button btnEliminar = new Button("Eliminar");
        EstiloBoton.aplicar(btnEliminar, "#ed8c8c", "#e80c22", "#f2aeb5");

        btnGuardar.setOnAction(e -> guardar());
        btnActualizar.setOnAction(e -> actualizar());
        btnEliminar.setOnAction(e -> eliminar());

        HBox botones;

        if(banderaModo.equals("Editar")){

            if(!rolUsuario.equals(Rol.ADMINISTRADOR_A)){

                botones = new HBox(10, btnActualizar);
            }else{
                botones = new HBox(10, btnActualizar, btnEliminar);

            }


        } else  {

            botones = new HBox(10, btnGuardar);
        }


        VBox box = new VBox(10, form, botones);
        box.setPadding(new Insets(15));

        return box;
    }


    //Cargar datos
    private void cargarDatos() {

        if(banderaModo.equals("Editar")){

            pacienteIdField.setText(String.valueOf(cita.getIdPaciente()));
            try {
                pacienteNombreLabel.setText(pacienteController.buscarPacientePorId(cita.getIdPaciente()).getNombre());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            doctoraIdField.setText(String.valueOf(cita.getIdDoctora()));
            //doctoraCombo.setItems(FXCollections.observableArrayList(usuarioController.listarDoctoresActivos()));
            for (Usuario u : doctoraCombo.getItems()) {

                if (u.getId() == cita.getIdDoctora()) {
                    doctoraCombo.setValue(u);
                    break;
                }

            }

            fechaPicker.setValue(cita.getFecha());

            horaInicioSpinner.getValueFactory().setValue(cita.getHoraInicio().getHour());
            minutoInicioSpinner.getValueFactory().setValue(cita.getHoraInicio().getMinute());

            horaFinSpinner.getValueFactory().setValue(cita.getHoraFin().getHour());
            minutoFinSpinner.getValueFactory().setValue(cita.getHoraFin().getMinute());

            estadoCombo.setValue(cita.getEstado());

            observacionesField.setText(cita.getObservaciones());

        } else if (banderaModo.equals("Nueva")) {
            pacienteIdField.setText(String.valueOf(paciente.getIdPaciente()));

            try {
                pacienteNombreLabel.setText(pacienteController.buscarPacientePorId(paciente.getIdPaciente()).getNombre());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            fechaPicker.setValue(LocalDate.now());

            estadoCombo.setValue(EstadoCita.PROGRAMADA);

        }


    }

    //Cargar doctoras
    private void cargarDoctores() {

        try {

            for (Usuario u : usuarioController.listarTodos()) {

                if (u.getRol().name().equals("DOCTOR_A") && u.getActivo()) {
                    doctoraCombo.getItems().add(u);
                }

            }

        } catch (Exception e) {
            mensaje.setText("Error cargando doctores");
        }
    }

    //Combo nombre doctoras
    private void configurarComboDoctores() {

        doctoraCombo.setCellFactory(cb -> new ListCell<Usuario>() {
            @Override
            protected void updateItem(Usuario item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getNombre());
            }
        });

        doctoraCombo.setButtonCell(new ListCell<Usuario>() {
            @Override
            protected void updateItem(Usuario item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getNombre());
            }
        });

    }

    //Guardar
    private void guardar() {

        if (doctoraCombo.getValue() == null) {
            mensaje.setText("Debes seleccionar un doctor/a");
            mostrarAlerta("Faltan datos", "Debe establecer un doctor/a para la cita");
            return;
        }

        if (estadoCombo.getValue() == null) {
            mensaje.setText("Debes seleccionar un estado de la cita");
            mostrarAlerta("Faltan datos", "Indique el estado de la cita");
            return;
        }

        // Validar fecha no anterior a hoy
        if (fechaPicker.getValue() == null) {
            mostrarAlerta("Fecha obligatoria", "Debes seleccionar una fecha para la cita.");
            return;
        }
        if (fechaPicker.getValue().isBefore(LocalDate.now())) {
            mostrarAlerta("Fecha no válida", "No se puede crear una cita en una fecha anterior a hoy.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar creación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres crear esta cita?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {

                    controller.registrarCita(
                            Integer.parseInt(pacienteIdField.getText()),
                            //Integer.parseInt(doctoraIdField.getText()),
                            doctoraCombo.getValue().getId(),
                            fechaPicker.getValue(),
                            LocalTime.of(horaInicioSpinner.getValue(), minutoInicioSpinner.getValue()),
                            LocalTime.of(horaFinSpinner.getValue(), minutoFinSpinner.getValue()),
                            estadoCombo.getValue().name(),
                            observacionesField.getText()
                    );

                    mensaje.setText("Cita guardada");
                    mostrarAlerta("Cita creada", "Cita guardada para: " + pacienteController.buscarPacientePorId(paciente.getIdPaciente()).getNombre());
                    stage.close();

                } catch (Exception e) {

                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    //Actualizar
    private void actualizar() {

        if (cita == null) {
            mensaje.setText("No hay cita seleccionada");
            return;
        }

        if (doctoraCombo.getValue() == null) {
            mensaje.setText("Debes seleccionar un doctor/a");
            return;
        }

        if (estadoCombo.getValue() == null) {
            mensaje.setText("Debes seleccionar un estado de la cita");
            return;
        }

        // Validar fecha no anterior a hoy
        if (fechaPicker.getValue() == null) {
            mostrarAlerta("Fecha obligatoria", "Debes seleccionar una fecha para la cita.");
            return;
        }
        if (fechaPicker.getValue().isBefore(LocalDate.now())) {
            mostrarAlerta("Fecha no válida", "No se puede modificar una cita a una fecha anterior a hoy.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar actualización");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres actualizar la cita #" + cita.getIdCita() + "?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {

                    controller.modificarCita(
                            cita.getIdCita(),
                            Integer.parseInt(pacienteIdField.getText()),
                            //Integer.parseInt(doctoraIdField.getText()),
                            doctoraCombo.getValue().getId(),
                            fechaPicker.getValue(),
                            LocalTime.of(horaInicioSpinner.getValue(), minutoInicioSpinner.getValue()),
                            LocalTime.of(horaFinSpinner.getValue(), minutoFinSpinner.getValue()),
                            estadoCombo.getValue().name(),
                            observacionesField.getText()
                    );

                    mensaje.setText("Cita actualizada");
                    mostrarAlerta("Cita actualizada", "Se ha actualizado la cita para: " + pacienteController.buscarPacientePorId(cita.getIdPaciente()).getNombre());
                    stage.close();
                } catch (Exception e) {

                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    //Eliminar
    private void eliminar() {

        if (cita == null) {
            mensaje.setText("No hay cita seleccionada");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de que quieres eliminar la cita #" + cita.getIdCita() + "?");

        confirm.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {

                try {

                    controller.eliminarCita(cita.getIdCita());

                    mensaje.setText("Cita eliminada");
                    mostrarAlerta("Cita eliminada", "Eliminada la cita de: " + pacienteController.buscarPacientePorId(cita.getIdPaciente()).getNombre());
                    stage.close();

                } catch (Exception e) {

                    mensaje.setText("Error: " + e.getMessage());
                }
            }
        });
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }


}





































