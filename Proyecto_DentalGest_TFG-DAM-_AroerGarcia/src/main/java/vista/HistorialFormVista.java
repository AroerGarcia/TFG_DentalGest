package vista;

import controller.PresupuestoTratamientoController;
import controller.HistorialController;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Paciente;
import modelo.Rol;
import service.SesionService;
import controller.PresupuestoController;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;
import modelo.PiezaDental;
import util.EstiloBoton;

import java.util.ArrayList;
import java.util.List;

import java.time.format.DateTimeFormatter;

public class HistorialFormVista {

    private Paciente paciente;

    private HistorialController controller = new HistorialController();

    private TableView<HistorialRow> tabla = new TableView<>();

    private ObservableList<HistorialRow> lista = FXCollections.observableArrayList();

    public HistorialFormVista(Paciente paciente){
        this.paciente = paciente;
    }

    private Rol rolUsuario;

    private Stage stage;

    public Stage mostrar(Stage stageAnterior){

        stage = new Stage();
        stage.setTitle("Historial de " + paciente.getNombre());

        this.rolUsuario= SesionService.getUsuario().getRol();

        //Bloqueamos la ventana anterior
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        BorderPane root = new BorderPane();

        root.setTop(crearDatosPaciente());
        root.setCenter(crearTabla());
        root.setBottom(crearBotones());

        cargarHistorial();

        // Fondo
        StackPane fondo = new StackPane();
        try {
            Image imagen = new Image(getClass().getResource("/imagenes/LogoFondo_Menu.png").toExternalForm());

            ImageView fondoImg = new ImageView(imagen);

            fondoImg.setPreserveRatio(false);
            fondoImg.fitWidthProperty().bind(stage.widthProperty());
            fondoImg.fitHeightProperty().bind(stage.heightProperty());

            fondo.getChildren().add(fondoImg);

        } catch (Exception e) {
            System.out.println("No se pudo cargar fondo");
        }

        fondo.getChildren().add(root);

        Scene scene = new Scene(fondo, 1000, 450);
        stage.setScene(scene);
        stage.show();

        //stageAnterior.hide();
        return stage;
    }

    // Cargar historial
    private void cargarHistorial(){

        try {

            List<String[]> datos = controller.obtenerHistorialVista(paciente.getDni());

            lista.clear();

            for(String[] d : datos){

                HistorialRow row = new HistorialRow();

                row.idHistorialProperty().set(d[0]);
                row.idTratamientoProperty().set(d[1]);
                row.citaProperty().set(d[2]);
                row.fechaProperty().set(d[3]);
                row.doctor_aProperty().set(d[4]);
                row.tratamientoProperty().set(d[5]);
                row.precioProperty().set(d[6]);
                row.piezaProperty().set(d[7]);
                row.observacionesProperty().set(d[8]);

                lista.add(row);
            }

            tabla.setItems(lista);

        }
        catch(Exception e){
            System.out.println("Error cargando historial: " + e.getMessage());
        }
    }

    //Datos del paciente
    private VBox crearDatosPaciente(){

        GridPane grid = new GridPane();

        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);

        // Estilo para las etiquetas clave
        String estiloClave = "-fx-font-weight: normal;";
        // Estilo para los valores
        String estiloValor = "-fx-font-weight: bold; -fx-text-fill: #2c3e50;";

        // Título
        Label lblTitulo = new Label("DATOS DEL PACIENTE");
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");



        //Columna izquierda
        //grid.add(new Label("Id_Paciente:"), 0, 0);
        Label lblId = new Label("Id: " + paciente.getCodigoPaciente());
        lblId.setStyle(estiloValor);
        grid.add(lblId, 0, 0);


        Label lblNombreClave = new Label("Nombre:");
        lblNombreClave.setStyle(estiloClave);
        grid.add(lblNombreClave, 0, 1);
        Label lblNombre = new Label(paciente.getNombre());
        lblNombre.setStyle(estiloValor);
        grid.add(lblNombre, 1, 1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Label lblFechaClave = new Label("Fecha Nac.:");
        lblFechaClave.setStyle(estiloClave);
        grid.add(lblFechaClave, 0, 2);
        Label lblFecha = new Label(paciente.getFechaNacimiento().format(formatter));
        lblFecha.setStyle(estiloValor);
        grid.add(lblFecha, 1, 2);

        Label lblAlergiasClave = new Label("Alergias:");
        lblAlergiasClave.setStyle(estiloClave);
        grid.add(lblAlergiasClave, 0, 3);
        Label lblAlergias = new Label(paciente.getAlergias());
        lblAlergias.setStyle(estiloValor);
        grid.add(lblAlergias, 1, 3);



        //Columna derecha
        Label lblSexoClave = new Label("Sexo:");
        lblSexoClave.setStyle(estiloClave);
        grid.add(lblSexoClave, 2, 1);
        Label lblSexo = new Label(paciente.getSexo().name());
        lblSexo.setStyle(estiloValor);
        grid.add(lblSexo, 3, 1);

        Label lblEdadClave = new Label("Edad:");
        lblEdadClave.setStyle(estiloClave);
        grid.add(lblEdadClave, 2, 2);
        Label lblEdad = new Label(String.valueOf(paciente.getEdad()));
        lblEdad.setStyle(estiloValor);
        grid.add(lblEdad, 3, 2);


        VBox box = new VBox(lblTitulo, grid);
        box.setPadding(new Insets(10));

        return box;
    }


    // Historial del paciente
    private VBox crearTabla(){

        // Estilo para los valores
        String estiloValor = "-fx-font-weight: bold; -fx-text-fill: #2c3e50;";

        tabla.setEditable(true);


        // Checkbox
        TableColumn<HistorialRow, Boolean> colSeleccion = new TableColumn<>("✓ Selección");
        colSeleccion.setCellValueFactory(data -> data.getValue().selectedProperty());
        colSeleccion.setCellFactory(CheckBoxTableCell.forTableColumn(colSeleccion));
        colSeleccion.setEditable(true);

        TableColumn<HistorialRow, String> colCita = new TableColumn<>("Cita");
        colCita.setCellValueFactory(d -> d.getValue().citaProperty());

        TableColumn<HistorialRow, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(d -> d.getValue().fechaProperty());

        TableColumn<HistorialRow, String> colDoctor_a = new TableColumn<>("Doctor/a");
        colDoctor_a.setCellValueFactory(d -> d.getValue().doctor_aProperty());

        TableColumn<HistorialRow, String> colTratamiento = new TableColumn<>("Tratamiento");
        colTratamiento.setCellValueFactory(d -> d.getValue().tratamientoProperty());

        TableColumn<HistorialRow, String> colPieza = new TableColumn<>("Pieza");
        colPieza.setCellValueFactory(d -> d.getValue().piezaProperty());

        TableColumn<HistorialRow, String> colPrecio = new TableColumn<>("Precio €");
        colPrecio.setCellValueFactory(d -> d.getValue().precioProperty());

        TableColumn<HistorialRow, String> colObservaciones = new TableColumn<>("Observaciones");
        colObservaciones.setCellValueFactory(d -> d.getValue().observacionesProperty());

        tabla.getColumns().addAll(colSeleccion, colCita, colFecha, colDoctor_a, colTratamiento, colPieza, colPrecio, colObservaciones);

        //tabla.setItems(lista);
        tabla.setPrefHeight(500);

        Label lblHistirial = new Label("HISTORIAL");
        lblHistirial.setStyle(estiloValor);

        VBox box = new VBox(10, lblHistirial, tabla);
        box.setPadding(new Insets(10));

        return box;
    }


    // Botones
    private HBox crearBotones(){

        Button btnEditarCita = new Button("Editar Cita");
        EstiloBoton.aplicar(btnEditarCita, "#989c9e", "#a88508", "#e0cf92");
        Button btnAgregar = new Button("Añadir Tratamiento");
        EstiloBoton.aplicar(btnAgregar, "#5c8a5f", "#0db520", "#abe0ae");
        Button btnModificar = new Button("Modificar Tratamiento");
        EstiloBoton.aplicar(btnModificar, "#49708f", "#1339d1", "#87bce8");
        Button btnEliminar = new Button("Eliminar Tratamiento");
        EstiloBoton.aplicar(btnEliminar, "#ed8c8c", "#e80c22", "#f2aeb5");
        Button btnPresupuesto = new Button("Generar Presupuesto");
        EstiloBoton.aplicar(btnPresupuesto, "#989c9e", "#a88508", "#e0cf92");

        btnEditarCita.setOnAction(e -> {

            HistorialRow seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una cita primero");
                return;
            }

            // El cita_id está en la propiedad cita (fila[0])
            int idCita = Integer.parseInt(seleccionada.citaProperty().get());

            GestionarCitaFormVista vista = new GestionarCitaFormVista(idCita, "Editar");
            Stage nuevaVentana = vista.mostrar(stage);

            // Al cerrar, recargamos el historial
            nuevaVentana.setOnHidden(event -> cargarHistorial());
        });


        btnAgregar.setOnAction(e -> {

            HistorialRow seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una cita primero");
                return;
            }

            int idCita = Integer.parseInt(seleccionada.citaProperty().get());

            GestionarTratamientoFormVista vista = new GestionarTratamientoFormVista(idCita, paciente.getIdPaciente());
            Stage nuevaVentana = vista.mostrar(stage);

            // Al cerrar recarga el historial para ver el tratamiento añadido
            nuevaVentana.setOnHidden(event -> cargarHistorial());
        });

        btnModificar.setOnAction(e -> {

            HistorialRow seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una cita primero");
                return;
            }

            // Comprobamos que tenga tratamiento (puede ser null si la cita no tiene ninguno)
            if (seleccionada.getIdHistorial() == null || seleccionada.getIdHistorial().equals("null")) {
                mostrarAlerta("Sin tratamiento", "Esta cita no tiene tratamiento que modificar");
                return;
            }

            int idCita      = Integer.parseInt(seleccionada.citaProperty().get());
            int idHistorial = Integer.parseInt(seleccionada.getIdHistorial());

            GestionarTratamientoFormVista vista = new GestionarTratamientoFormVista(idCita, paciente.getIdPaciente(), idHistorial, "Modificar");
            Stage nuevaVentana = vista.mostrar(stage);
            nuevaVentana.setOnHidden(event -> cargarHistorial());
        });

        btnEliminar.setOnAction(e -> {

            HistorialRow seleccionada = tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                mostrarAlerta("Faltan datos", "Selecciona una cita primero");
                return;
            }

            if (seleccionada.getIdHistorial() == null || seleccionada.getIdHistorial().equals("null")) {
                mostrarAlerta("Sin tratamiento", "Esta cita no tiene tratamiento que eliminar");
                return;
            }

            int idCita      = Integer.parseInt(seleccionada.citaProperty().get());
            int idHistorial = Integer.parseInt(seleccionada.getIdHistorial());

            GestionarTratamientoFormVista vista = new GestionarTratamientoFormVista(idCita, paciente.getIdPaciente(), idHistorial, "Eliminar");
            Stage nuevaVentana = vista.mostrar(stage);
            nuevaVentana.setOnHidden(event -> cargarHistorial());
        });

        btnPresupuesto.setOnAction(e -> {

            //Comprobar checkbox
            List<HistorialRow> seleccionadas = lista.stream()
                    .filter(HistorialRow::isSelected)
                    .collect(java.util.stream.Collectors.toList());

            if (seleccionadas.isEmpty()) {
                mostrarAlerta("Faltan datos", "Marca al menos un tratamiento con el ✔ checkbox.");
                return;
            }

            //Comprobar tratamiento en filas de checkbox
            for (HistorialRow row : seleccionadas) {
                if (row.getIdHistorial() == null || row.getIdHistorial().equals("null")) {
                    mostrarAlerta("Sin tratamiento", "Una de las filas seleccionadas no tiene tratamiento asignado.");
                    return;
                }
            }

            // Lista de PresupuestoTratamiento para calcular total
            List<PresupuestoTratamiento> tratamientos = new ArrayList<>();
            double total = 0;

            //Construir observaciones desde los tratamientos
            StringBuilder obsBuilder = new StringBuilder();

            for (HistorialRow row : seleccionadas) {
                try {
                    int idTratamiento = Integer.parseInt(row.getIdTratamiento());
                    double precio = Double.parseDouble(row.getPrecio());
                    PiezaDental pieza = PiezaDental.valueOf(row.piezaProperty().get());

                    PresupuestoTratamiento pt = new PresupuestoTratamiento(idTratamiento, pieza, precio);
                    pt.setObservaciones(row.observacionesProperty().get());
                    tratamientos.add(pt);

                    total += precio;

                    //Concatena observaciones que no están vacías
                    String obs = row.observacionesProperty().get();
                    if (obs != null && !obs.isBlank()) {
                        obsBuilder.append(obs).append(" | ");
                    }

                } catch (Exception ex) {
                    mostrarAlerta("Error", "Error procesando tratamiento: " + ex.getMessage());
                    return;
                }
            }

            // Quita el ultimo separador
            String observacionesPresupuesto = obsBuilder.toString();
            if (observacionesPresupuesto.endsWith(" | ")) {
                observacionesPresupuesto = observacionesPresupuesto.substring(0, observacionesPresupuesto.length() - 3);
            }

            //Generar un presupuesto con observaciones
            Presupuesto presupuesto = new Presupuesto(paciente.getIdPaciente(), observacionesPresupuesto);
            presupuesto.setTotal(total);
            presupuesto.setTratamientos(tratamientos);

            // Antes del Alert
            final double totalFinal = total;

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmar generación");
            confirm.setHeaderText(null);
            confirm.setContentText("¿Quieres generar el presupuesto?\n\nTotal: " + String.format("%.2f €", total));

            confirm.showAndWait().ifPresent(respuesta -> {
                if (respuesta == ButtonType.OK) {

                    //Guardar en BD y abrir vista documento
                    try {
                        int idGenerado = new PresupuestoController().registrar(presupuesto);

                        //Recargar desde BD para tener fecha y nombres completos
                        PresupuestoController presupuestoController = new PresupuestoController();
                        PresupuestoTratamientoController ptController = new PresupuestoTratamientoController();

                        Presupuesto presupuestoCompleto = presupuestoController.buscarPorId(idGenerado);
                        List<PresupuestoTratamiento> tratamientosCompletos = ptController.listarPorPresupuesto(idGenerado);
                        presupuestoCompleto.setTratamientos(tratamientosCompletos);

                        mostrarAlerta("Presupuesto generado",
                                "Presupuesto #" + idGenerado + " creado correctamente.\nTotal: " +
                                        String.format("%.2f €", totalFinal));

                        //Abre una vista con el presupuesto completo para implimir
                        new VistaDocumentoPresupuesto(presupuestoCompleto, paciente.getNombre()).mostrar(stage);

                    } catch (Exception ex) {
                        mostrarAlerta("Error", "No se pudo guardar el presupuesto: " + ex.getMessage());
                    }
                }

            });
        });


        HBox box;
        if(rolUsuario.equals(Rol.ADMINISTRADOR_A)){
            box = new HBox(20, btnEditarCita, btnAgregar, btnModificar, btnEliminar, btnPresupuesto);
        }else if(rolUsuario.equals(Rol.SECRETARIO_A)) {
            box = new HBox(20, btnEditarCita, btnAgregar, btnModificar, btnPresupuesto);
        }else {
            box = new HBox(20, btnAgregar);
        }

        box.setPadding(new Insets(15));

        return box;
    }




    // CLASE INTERNA
    public static class HistorialRow {

        private BooleanProperty selected = new SimpleBooleanProperty(false);

        private StringProperty cita = new SimpleStringProperty();
        private StringProperty fecha = new SimpleStringProperty();
        private StringProperty doctor_a = new SimpleStringProperty();
        private StringProperty tratamiento = new SimpleStringProperty();
        private StringProperty pieza = new SimpleStringProperty();
        private StringProperty observaciones = new SimpleStringProperty();
        private StringProperty idTratamiento = new SimpleStringProperty();
        private StringProperty precio = new SimpleStringProperty();

        private StringProperty idHistorial = new SimpleStringProperty();

        public StringProperty idHistorialProperty() { return idHistorial; }
        public String getIdHistorial() { return idHistorial.get(); }

        public StringProperty idTratamientoProperty() { return idTratamiento; }
        public String getIdTratamiento() { return idTratamiento.get(); }

        public StringProperty precioProperty() { return precio; }
        public String getPrecio() { return precio.get(); }

        public BooleanProperty selectedProperty() { return selected; }
        public boolean isSelected() { return selected.get(); }

        public StringProperty citaProperty() { return cita; }
        public StringProperty fechaProperty() { return fecha; }
        public StringProperty doctor_aProperty() { return doctor_a; }
        public StringProperty tratamientoProperty() { return tratamiento; }
        public StringProperty piezaProperty() { return pieza; }
        public StringProperty observacionesProperty() { return observaciones; }

        public String getTratamiento() { return tratamiento.get(); }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}