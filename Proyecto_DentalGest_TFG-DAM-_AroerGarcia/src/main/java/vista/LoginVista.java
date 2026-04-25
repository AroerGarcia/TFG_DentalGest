package vista;

import controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import modelo.Usuario;
import modelo.Rol;
import service.SesionService;
import util.EstiloBoton;


public class LoginVista {

    private LoginController controller = new LoginController();

    private TextField userField = new TextField();
    private PasswordField passField = new PasswordField();
    private Label mensaje = new Label();

    public void mostrarLogin(Stage stage) {

        BorderPane root = new BorderPane();

        // Boton configuración bd
        Font miFuente = new Font("Arial", 24);
        Button btnConfig = new Button("⚙");
        btnConfig.setFont(miFuente);
        btnConfig.setFocusTraversable(false); //Quitamos el foco de este boton
        btnConfig.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-size: 18px;" +
                        "-fx-cursor: hand;"
        );

        btnConfig.setOnAction(e -> {
            new ConfiguraBDFormVista().mostrar(stage);
        });

        //Ubicacion
        HBox topBar = new HBox(btnConfig);
        topBar.setAlignment(Pos.TOP_RIGHT);
        topBar.setPadding(new Insets(10));

        //Añadimos un panel y hacemos que pueda coger el focus
        Pane dummyFocus = new Pane();
        dummyFocus.setFocusTraversable(true);

        root.setTop(topBar);
        root.setBottom(dummyFocus);




        root.setStyle(
                "-fx-background-image: url('/imagenes/LogoFondo_Login.png');" +
                        "-fx-background-size: cover;"
        );

        VBox box = new VBox(10);

        box.setPadding(new Insets(20));
        box.setMaxWidth(300);

        // Central
        box.setAlignment(Pos.CENTER);

        userField.setPromptText("Usuario");
        passField.setPromptText("Contraseña");



        //Hacemos login con Enter
        //userField.setOnAction(e -> login(stage));
        //passField.setOnAction(e -> login(stage));
        //userField.setFocusTraversable(false); //Quitamos el foco de este elemento
        //passField.setFocusTraversable(false); //Quitamos el foco de este elemento


        // Titulo
        Label titulo = new Label("");
        titulo.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: blue;" +
                        "-fx-font-size: 16px;"
        );

        Button btnLogin = new Button("LOGIN");
        btnLogin.setDefaultButton(true);//Hacemos login con Enter
        EstiloBoton.aplicar(btnLogin, "#6997b5", "#525659", "#93b8a8");
        //btnLogin.setStyle("-fx-background-color: #93b8a8; -fx-text-fill: white;");

        // Boton
        btnLogin.setPrefWidth(200);
        btnLogin.setPrefHeight(40);


        VBox.setMargin(btnLogin, new Insets(20, 0, 20, 0));

        btnLogin.setOnAction(e -> login(stage));

        //mensaje
        mensaje.setStyle("-fx-text-fill: red;");

        box.getChildren().addAll(
                titulo,
                userField,
                passField,
                btnLogin,
                mensaje
        );

        // Mostar fondo
        BorderPane.setMargin(box, new Insets(0, 0, 80, 0));

        root.setCenter(box);

        Scene scene = new Scene(root, 450, 315);

        //Hacemos que el panel vacio tenga el focus por defecto
        scene.setOnMouseClicked(e -> dummyFocus.requestFocus());
        stage.setOnShown(e -> dummyFocus.requestFocus());

        stage.setScene(scene);
        stage.setTitle("Login");
        stage.setResizable(false);
        stage.setResizable(false);
        stage.show();
    }

    private void login(Stage stage) {

        String user = userField.getText();
        String pass = passField.getText();

        Usuario u = controller.login(user, pass);
        SesionService.setUsuario(u);

        if (u == null) {
            mensaje.setText("Usuario o contraseña incorrectos");
            return;
        }

        stage.close();

        if (u.getRol() == Rol.ADMINISTRADOR_A) {
            new MenuAdminVista().mostrar(stage);
        } else if (u.getRol() == Rol.SECRETARIO_A) {
            new MenuSecretariaVista().mostrar(stage);
        } else if (u.getRol() == Rol.DOCTOR_A) {
            new MenuDoctoraVista().mostrar(stage);
        }
    }
}