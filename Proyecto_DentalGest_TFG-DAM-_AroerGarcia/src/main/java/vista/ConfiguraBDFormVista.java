package vista;

import dao.UsuarioDAO;
import javafx.stage.Modality;
import modelo.*;
import bbdd.ConfiguracionJSON;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class ConfiguraBDFormVista {

    private static final String RUTA = "config/ConfiguracionBD.json";


    public void mostrar(Stage stageAnterior) {

        Stage stage = new Stage();
        stage.setTitle("Configuración Base de Datos");

        //Bloqueamos la ventana anterior
        stage.initOwner(stageAnterior);
        stage.initModality(Modality.WINDOW_MODAL);

        // Papa mostrar los datos actuales de la conexion
        ConfiguraBD config;
        try {
            config = ConfiguracionJSON.cargar();
        } catch (Exception e) {
            config = new ConfiguraBD();
        }

        // Campos
        TextField txtHost = new TextField(config.getDbHost());
        TextField txtPuerto = new TextField(config.getDbPort());
        TextField txtNombre = new TextField(config.getDbNombre());
        TextField txtUsuario = new TextField(config.getDbUser());
        PasswordField txtPassword = new PasswordField();
        txtPassword.setText(config.getDbPass());

        // Labels de valor actual
        Label lblHost = new Label((config.getDbHost().isEmpty() ? "Empty" : config.getDbHost()));
        Label lblPuerto = new Label((config.getDbPort().isEmpty() ? "Empty" : config.getDbPort()));
        Label lblNombre = new Label((config.getDbNombre().isEmpty() ? "Empty" : config.getDbNombre()));
        Label lblUsuario = new Label((config.getDbUser().isEmpty() ? "Empty" : config.getDbUser()));
        Label lblPassword = new Label((config.getDbPass().isEmpty() ? "Empty" : "********"));

        Button btnAceptar = new Button("Aceptar");
        btnAceptar.setPrefWidth(150);
        Button btnCreaAdmin = new Button("Crear Administrador Base");
        btnCreaAdmin.setPrefWidth(175);

        // GridPane con 3 columnas
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        // Fila 0 - Host
        grid.add(new Label("Host:"), 0, 0);
        grid.add(txtHost, 1, 0);
        grid.add(lblHost, 2, 0);

        // Fila 1 - Puerto
        grid.add(new Label("Puerto:"), 0, 1);
        grid.add(txtPuerto, 1, 1);
        grid.add(lblPuerto, 2, 1);

        // Fila 2 - Nombre BD
        grid.add(new Label("Nombre BD:"), 0, 2);
        grid.add(txtNombre, 1, 2);
        grid.add(lblNombre, 2, 2);

        // Fila 3 - Usuario
        grid.add(new Label("Usuario:"), 0, 3);
        grid.add(txtUsuario, 1, 3);
        grid.add(lblUsuario, 2, 3);

        // Fila 4 - Password
        grid.add(new Label("Password:"), 0, 4);
        grid.add(txtPassword, 1, 4);
        grid.add(lblPassword, 2, 4);

        //Boton aceptar,
        File archivo = new File(RUTA);

        if (archivo.exists()) {
            grid.add(btnAceptar, 1, 5);


        } else {
            grid.add(btnCreaAdmin, 1, 5);

        }

        //Guardar configuracion
        btnAceptar.setOnAction(e -> {
            ConfiguraBD nuevaConfig = new ConfiguraBD(
                    txtHost.getText(),
                    txtPuerto.getText(),
                    txtNombre.getText(),
                    txtUsuario.getText(),
                    txtPassword.getText()
            );

            try {
                ConfiguracionJSON.guardar(nuevaConfig);
                mostrarAlerta("Guardado", "Configuración guardada correctamente");
                stage.close();
            } catch (Exception ex) {
                mostrarAlerta("Error", ex.getMessage());
            }
        });

        // Guardar configuración con usuario Admin de base
        btnCreaAdmin.setOnAction(e -> {
            ConfiguraBD nuevaConfig = new ConfiguraBD(
                    txtHost.getText(),
                    txtPuerto.getText(),
                    txtNombre.getText(),
                    txtUsuario.getText(),
                    txtPassword.getText()
            );

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario admin = new Usuario("Admin", "00000000A", LocalDate.of(1976,05,06), 50, Sexo.OTROS, "Sistema_Root", "000000000", "admin@admin.com", Especialidad.ADMINISTRACION, Rol.ADMINISTRADOR_A,  true); //Importante: activo=true para poder acceder al sistema

            try {
                ConfiguracionJSON.guardar(nuevaConfig);
                mostrarAlerta("Guardado", "Configuración guardada correctamente");


                usuarioDAO.eliminar(admin.getDni());
                System.out.println(admin.getDni());
                usuarioDAO.registrar(admin);

                mostrarAlerta("Administrador root creado", "Administrador creado: Usuario: A_00000000A  Contraseña: 00000000A");

                stage.close();
            } catch (SQLException | IOException ex) {
                try {
                    ConfiguracionJSON.guardar(nuevaConfig);
                    usuarioDAO.eliminarByUsername(admin.getUsername());
                    usuarioDAO.registrar(admin);
                    mostrarAlerta("Administrador root creado", "Se ha creado un usuario administrador con los siguientes datos:\n Usuario: A_00000000A  Contraseña: 00000000A");

                } catch ( Exception exc) {
                    mostrarAlerta("Error", exc.getMessage());
                    System.out.println("No se creo");
                }

            }
        });

        stage.setScene(new Scene(grid, 400, 300));
        stage.setResizable(false);
        stage.show();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}