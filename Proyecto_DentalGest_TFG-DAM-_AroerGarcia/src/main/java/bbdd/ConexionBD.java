package bbdd;

import modelo.ConfiguraBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

//La conexion llama aL sgbd (postgresql)
public final class ConexionBD {//Hacemos esta clase final para que no puedan crear instancia de esta clase

        //Private para que no se pueda hacer instancias desde fuera
        private ConexionBD(){

        }

        //Creamos la funcion para la conexion que devuelve una conexion
        public static Connection getConnection() throws SQLException {

            //Obtenemos los datos para conectar a la base de datos
            ConfiguraBD config = ConfiguracionJSON.cargar();

            //Para saber con quien nos que tenemos conectar
            String HOST= System.getenv().getOrDefault("PG_HOST",  config.getDbHost());
            String PORT= System.getenv().getOrDefault("PG_PORT",  config.getDbPort());
            String DB= System.getenv().getOrDefault("PG_DB",  config.getDbNombre());
            String USER= System.getenv().getOrDefault("PG_USER",  config.getDbUser());
            String PASS= System.getenv().getOrDefault("PG_PASS",  config.getDbPass());


            //Le damos una URL a la conexion; Es el apuntador a la base de datos
            final String URL="jdbc:postgresql://"+HOST + ":" + PORT + "/" + DB; //Standar de conexion

            //Guardamso las propiedades de la conexion
            Properties p= new Properties();

            p.setProperty("user", USER);
            p.setProperty("password", PASS);

            //Devolvemos el objeto de la conexion
            return DriverManager.getConnection(URL, p);

        }

}
