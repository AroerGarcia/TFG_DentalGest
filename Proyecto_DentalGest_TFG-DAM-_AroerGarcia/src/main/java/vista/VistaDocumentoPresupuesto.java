package vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;
import util.EstiloBoton;
import util.GeneradorPDF;

import java.time.format.DateTimeFormatter;

public class VistaDocumentoPresupuesto {

    private final Presupuesto presupuesto;
    private final String nombrePaciente;

    public VistaDocumentoPresupuesto(Presupuesto presupuesto, String nombrePaciente) {
        this.presupuesto = presupuesto;
        this.nombrePaciente = nombrePaciente;
    }

    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Presupuesto #" + presupuesto.getId());
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        VBox root = new VBox(20);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: white;");

        //Cabecera
        Label lblEmpresa = new Label("CLÍNICA DENTAL");
        lblEmpresa.setFont(new Font("Arial", 22));
        lblEmpresa.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label lblTitulo = new Label("PRESUPUESTO #" + presupuesto.getId());
        lblTitulo.setFont(new Font("Arial", 16));
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-text-fill: #4d6f85;");

        HBox cabecera = new HBox();
        cabecera.setAlignment(Pos.CENTER_LEFT);
        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);
        cabecera.getChildren().addAll(lblEmpresa, espaciador, lblTitulo);

        //Datos paciente
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        GridPane datos = new GridPane();
        datos.setHgap(20);
        datos.setVgap(8);

        datos.add(etiqueta("Paciente:"), 0, 0);
        datos.add(valor(nombrePaciente), 1, 0);

        datos.add(etiqueta("Fecha:"), 0, 1);
        datos.add(valor(presupuesto.getFecha() != null ? presupuesto.getFecha().format(fmt) : "-"), 1, 1);

        if (presupuesto.getObservaciones() != null && !presupuesto.getObservaciones().isBlank()) {
            datos.add(etiqueta("Observaciones:"), 0, 2);
            datos.add(valor(presupuesto.getObservaciones()), 1, 2);
        }

        //Tabla de tratamientos
        TableView<PresupuestoTratamiento> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PresupuestoTratamiento, String> colNombre = new TableColumn<>("Tratamiento");
        colNombre.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getNombreTratamiento() != null ? d.getValue().getNombreTratamiento() : "-"));

        TableColumn<PresupuestoTratamiento, String> colPieza = new TableColumn<>("Pieza");
        colPieza.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getPiezaDental() != null ? d.getValue().getPiezaDental().name() : "-"));

        TableColumn<PresupuestoTratamiento, String> colObservaciones = new TableColumn<>("Observaciones");
        colObservaciones.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getObservaciones()));

        TableColumn<PresupuestoTratamiento, String> colPrecio = new TableColumn<>("Precio €");
        colPrecio.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f", d.getValue().getPrecioAplicado())));

        tabla.getColumns().addAll(colNombre, colPieza, colObservaciones, colPrecio);
        tabla.getItems().addAll(presupuesto.getTratamientos());
        tabla.setPrefHeight(200);

        //Total
        Label lblTotal = new Label(String.format("TOTAL:  %.2f €", presupuesto.getTotal()));
        lblTotal.setFont(new Font("Arial", 16));
        lblTotal.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        HBox boxTotal = new HBox(lblTotal);
        boxTotal.setAlignment(Pos.CENTER_RIGHT);

        //Botones
        Button btnCerrar = new Button("Cerrar");
        EstiloBoton.aplicar(btnCerrar, "#989c9e", "#404242", "#d7dbdb");
        btnCerrar.setOnAction(e -> stage.close());

        Button btnImprimir = new Button("Imprimir PDF");
        EstiloBoton.aplicar(btnImprimir, "#49708f", "#1339d1", "#87bce8");
        btnImprimir.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar PDF");
            fileChooser.setInitialFileName("Presupuesto_" + presupuesto.getId() + ".pdf");
            fileChooser.setInitialDirectory(
                    new java.io.File(System.getProperty("user.home") + java.io.File.separator + "/Downloads")
            );
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PDF", "*.pdf")
            );

            java.io.File archivo = fileChooser.showSaveDialog(stage);

            if (archivo == null) return;

            try {
                //String ruta = GeneradorPDF.generarPresupuesto(presupuesto, nombrePaciente);
                GeneradorPDF.generarPresupuesto(presupuesto, nombrePaciente, archivo.getAbsolutePath());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("PDF generado");
                alert.setHeaderText(null);
                alert.setContentText("PDF guardado en:\n" + archivo.getAbsolutePath());
                alert.showAndWait();
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("No se pudo generar el PDF: " + ex.getMessage());
                alert.showAndWait();
            }
        });

        HBox boxBoton = new HBox(10, btnImprimir, btnCerrar);
        boxBoton.setAlignment(Pos.CENTER_RIGHT);

        //Separador
        Separator sep = new Separator();

        root.getChildren().addAll(cabecera, sep, datos, new Label("Tratamientos:"), tabla, boxTotal, boxBoton);

        Scene scene = new Scene(root, 650, 550);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-weight: bold;");
        return l;
    }

    private Label valor(String texto) {
        return new Label(texto);
    }
}
