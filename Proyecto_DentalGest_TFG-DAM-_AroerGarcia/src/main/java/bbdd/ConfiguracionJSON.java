package bbdd;


import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.control.Alert;
import modelo.ConfiguraBD;

import java.io.File;
import java.io.IOException;

public class ConfiguracionJSON {

    //DESARROLLO
    private static final String RUTA = "config/ConfiguracionBD.json";

//    //PRODUCCION
//    private static final String RUTA = System.getenv("APPDATA")
//            + java.io.File.separator + "DentalGest"
//            + java.io.File.separator + "config"
//            + java.io.File.separator + "ConfiguracionBD.json";



    //Guardamos el .json
    public static void guardar(ConfiguraBD config) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        //DESARROLLO
        // Sobrescribe el archivo: DESARROLLO
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(RUTA), config);

        //PRODUCCION
//        // Crear la carpeta si no existe
//        File archivo = new File(RUTA);
//        archivo.getParentFile().mkdirs();
//
//        // Sobrescribe el archivo
//        mapper.writerWithDefaultPrettyPrinter()
//                .writeValue(archivo, config);


    }


    //Cargamos el .json
    public static ConfiguraBD cargar() {

        ConfiguraBD config;
        try {
            ObjectMapper mapper = new ObjectMapper();
            File file = new File(RUTA);

            if (!file.exists()) {
                mostrarAlerta("Atención", "No se encontró el archivo 'ConfiguracionBD.json' en la carpeta config");
                config = new ConfiguraBD();
            } else {
                config = mapper.readValue(file, ConfiguraBD.class);
            }

            // Validación básica de campos
            if (config.getDbHost() == null || config.getDbPort() == null ||
                    config.getDbNombre() == null || config.getDbUser() == null ||
                    config.getDbPass() == null ||
                    config.getDbHost().isEmpty() || config.getDbPort().isEmpty() ||
                    config.getDbNombre().isEmpty() || config.getDbUser().isEmpty() ||
                    config.getDbPass().isEmpty()) {

                mostrarAlerta("Error", "Error en datos de configuración de la base de datos.\nPor favor, ingrese los datos nuevamente");
                //config = new ConfiguraBD(); // O podrías cerrar la app, según prefieras
                config = mapper.readValue(file, ConfiguraBD.class);
            }

        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo cargar la configuración: " + e.getMessage());
            config = new ConfiguraBD();
        }

        return config;
    }

    // Mostrar alerta
    private static void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }


}