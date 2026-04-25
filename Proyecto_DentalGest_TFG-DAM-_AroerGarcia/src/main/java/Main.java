import javafx.application.Application;
import javafx.stage.Stage;
import vista.LoginVista;

public class Main extends Application {

    public static void main(String[] args) {

        launch(args); //Lanzamos la app

    }


    //Metodo obligatorio de la clase abstracta Application
    @Override
    public void start(Stage stage) throws Exception {

        LoginVista login = new LoginVista();
        login.mostrarLogin(stage);
    }


}
