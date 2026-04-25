package vista;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import modelo.Rol;
import modelo.Usuario;
import service.SesionService;
import util.EstiloBoton;


public class MenuAdminVista {

    private Usuario usuario;
    private Rol rolUsuario;
    //private Rol rolMenu;

    public MenuAdminVista(){
        this.usuario = SesionService.getUsuario();
        this.rolUsuario = SesionService.getUsuario().getRol();
        //rolMenu=Rol.ADMINISTRADOR_A;
    }

    public void mostrar(Stage stage) {

        //this.usuario = SesionService.getUsuario();
        //Stage stage = new Stage();

        BorderPane root = new BorderPane();

        // Fondo
        root.setStyle(
                "-fx-background-image: url('/imagenes/LogoFondo_Menu.png');" +
                        "-fx-background-size: cover;"
        );

        // Arriba
        BorderPane topPane = new BorderPane();
        topPane.setPadding(new Insets(20));

        // Boton salir
        Button btnSalir = new Button("Salir");
        EstiloBoton.aplicar(btnSalir, "#989c9e", "#404242", "#d7dbdb");
        btnSalir.setOnAction(e -> {
            SesionService.cerrarSesion();
            stage.close();
            new LoginVista().mostrarLogin(new Stage());
        });

        // Boton cambia datos de acceso
        Font miFuente = new Font("Arial", 32);
        Button btnConfig = new Button("⚙");
        btnConfig.setFont(miFuente);
        btnConfig.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-size: 24px;" +
                        "-fx-cursor: hand;"
        );
        btnConfig.setOnAction(e -> {
            new ConfiguraAccesoFormVista().mostrar(stage);
        });

        topPane.setLeft(btnSalir);
        topPane.setRight(btnConfig);

        // Centro
        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(30);
        grid.setAlignment(Pos.CENTER);



        // Botones
        Button btnPacientes = crearBoton("Pacientes");
        EstiloBoton.aplicar(btnPacientes);
        btnPacientes.setOnAction(e -> {
            //stage.close();
            new PacienteFormVista().mostrar(stage);
        });


        Button btnTratamientos = crearBoton("Tratamientos");
        EstiloBoton.aplicar(btnTratamientos);
        btnTratamientos.setOnAction(e -> {
            //stage.close();
            new TratamientoFormVista().mostrar(stage);
        });

        Button btnCitas = crearBoton("Citas");
        EstiloBoton.aplicar(btnCitas);
        btnCitas.setOnAction(e -> {
            //stage.close();
            new CitaFormVista().mostrar(stage);
        });



        Button btnPresupuestos = crearBoton("Presupuestos");
        EstiloBoton.aplicar(btnPresupuestos);
        btnPresupuestos.setOnAction(e -> {
            //stage.close();
            new PresupuestoFormVista().mostrar(stage);
        });

        Button btnFacturas = crearBoton("Facturas");
        EstiloBoton.aplicar(btnFacturas);
        btnFacturas.setOnAction(e -> {
            //stage.close();
            new FacturaFormVista().mostrar(stage);
        });



        Button btnUsuarios = crearBoton("Usuarios");
        EstiloBoton.aplicar(btnUsuarios);
        btnUsuarios.setOnAction(e -> {
            //stage.close();
            new UsuarioFormVista().mostrar(stage);
        });



        // Grid
        if(Rol.ADMINISTRADOR_A.equals(rolUsuario)){
            grid.add(btnPacientes, 0, 0);
            grid.add(btnTratamientos, 1, 0);
            grid.add(btnCitas, 2, 0);

            grid.add(btnPresupuestos, 0, 1);
            grid.add(btnFacturas, 1, 1);
            grid.add(btnUsuarios, 2, 1);
        } else if (Rol.SECRETARIO_A.equals(rolUsuario)) {
            grid.add(btnPacientes, 0, 0);
            grid.add(btnTratamientos, 1, 0);
            grid.add(btnCitas, 2, 0);

            grid.add(btnPresupuestos, 0, 1);
            grid.add(btnFacturas, 1, 1);


        } else if (Rol.DOCTOR_A.equals(rolUsuario)) {
            grid.add(btnPacientes, 0, 0);
            grid.add(btnCitas, 2, 0);

        }


        //Root
        root.setTop(topPane);
        root.setCenter(grid);

        Scene scene = new Scene(root, 900, 600);

        stage.centerOnScreen();

        stage.setScene(scene);
        stage.setTitle("Menú Administrador/a - (" + usuario.getNombre() + ")");
        //stage.setResizable(false);
        //stage.setMaximized(true); // Mximizamos??
        stage.show();
    }



    // Metodo para crear botones
    private Button crearBoton(String texto) {
        Button btn = new Button(texto);

        btn.setPrefWidth(200);
        btn.setPrefHeight(50);

        btn.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-radius: 5;"
        );

        return btn;
    }
}