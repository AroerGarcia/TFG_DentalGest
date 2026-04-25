package modelo;

public class ConfiguraBD {

    //Variables de la clase
    private String dbHost;
    private String dbPort;
    private String dbNombre;
    private String dbUser;
    private String dbPass;

    //Creamos un constructor
    public ConfiguraBD() {
        //Configuracion por defecto
        this.dbHost = "HOST";
        this.dbPort = "PUERTO";
        this.dbNombre = "NOMBRE_BD";
        this.dbUser = "USUARIO";
        this.dbPass = "PASSWORD";
    }

    public ConfiguraBD(String dbHost, String dbPort, String dbNombre, String dbUser, String dbPass) {
        this.dbHost = dbHost;
        this.dbPort = dbPort;
        this.dbNombre = dbNombre;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
    }


    public String getDbHost() {
        return dbHost;
    }

    public void setDbHost(String dbHost) {
        this.dbHost = dbHost;
    }

    public String getDbPort() {
        return dbPort;
    }

    public void setDbPort(String dbPort) {
        this.dbPort = dbPort;
    }

    public String getDbNombre() {
        return dbNombre;
    }

    public void setDbNombre(String dbNombre) {
        this.dbNombre = dbNombre;
    }

    public String getDbUser() {
        return dbUser;
    }

    public void setDbUser(String dbUser) {
        this.dbUser = dbUser;
    }

    public String getDbPass() {
        return dbPass;
    }

    public void setDbPass(String dbPass) {
        this.dbPass = dbPass;
    }
}
