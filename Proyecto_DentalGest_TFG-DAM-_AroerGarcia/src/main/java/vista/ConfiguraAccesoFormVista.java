package vista;

import controller.UsuarioController;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Usuario;
import service.SesionService;
import util.EstiloBoton;

public class ConfiguraAccesoFormVista {

    private UsuarioController controller = new UsuarioController();

    private TextField txtUser;
    private PasswordField txtPass;

    public void mostrar(Stage stageAnterior) {
        Usuario usuario = SesionService.getUsuario();

        Stage stage = new Stage();
        stage.setTitle("Configuración de acceso - (" + usuario.getNombre() + ")");

        //Bloqueamos la ventana anterior
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        txtUser = new TextField();
        txtPass = new PasswordField();

        // Cargar usuario actual
        txtUser.setText(SesionService.getUsuario().getUsername());

        Button btnCancelar = new Button("Cancelar");
        EstiloBoton.aplicar(btnCancelar, "#989c9e", "#404242", "#d7dbdb");
        Button btnCambiar = new Button("Cambiar datos");
        EstiloBoton.aplicar(btnCambiar, "#49708f", "#1339d1", "#87bce8");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);


        grid.add(new Label("Perfil: " + usuario.getNombre()), 1, 0);

        grid.add(new Label("Nuevo usuario:"), 0, 1);
        grid.add(txtUser, 1, 1);

        grid.add(new Label("Nueva contraseña:"), 0, 2);
        grid.add(txtPass, 1, 2);

        grid.add(btnCancelar, 1, 3);
        grid.add(btnCambiar, 2, 3);

        btnCambiar.setOnAction(e -> {

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirmar");
            confirm.setHeaderText("¿Seguro que quieres cambiar los datos datos de acceso?");
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.OK) {

                try {
                    controller.cambiarAcceso(txtUser.getText(), txtPass.getText());

                    limpiarFormulario();

                    mostrarAlerta("OK", "Datos actualizados");
                    stage.close();

                } catch (Exception ex) {
                    mostrarAlerta("Error", ex.getMessage());
                }
            }


        });

        btnCancelar.setOnAction(e -> {
            stage.close();

        });

        stage.setScene(new Scene(grid, 425, 175));
        //stage.setResizable(false);
        stage.show();
    }

    private void limpiarFormulario() {

        txtUser.clear();
        txtPass.clear();

        txtUser.setStyle("");
        txtPass.setStyle("");

    }

    private void mostrarAlerta(String t, String m) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }
}