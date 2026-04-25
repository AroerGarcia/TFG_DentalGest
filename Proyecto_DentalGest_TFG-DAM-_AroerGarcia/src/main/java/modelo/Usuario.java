package modelo;

import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.time.LocalDate;


public class Usuario {


    private int id;

    private String codigoUsuario;
    private String nombre;
    private String dni;
    private LocalDate fechaNacimiento;
    private int edad;
    private Sexo sexo;
    private String direccion;
    private String telefono;
    private String email;
    private Especialidad especialidad;
    private Rol rol;
    private String username;
    private String passwordHash;
    private boolean activo;


    public Usuario() {
    }

    //Crear usuario
    public Usuario(String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String direccion, String telefono, String email, Especialidad especialidad, Rol rol, boolean activo) {

        this.codigoUsuario = generaCodigoUsuario(rol, dni);
        this.nombre = nombre;
        this.dni = dni;
        this.fechaNacimiento = fechaNacimiento;
        this.edad = edad;
        this.sexo = sexo;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.especialidad = especialidad;
        this.rol = rol;
        this.username = codigoUsuario;
        this.passwordHash = crearPasswordHash(dni);
        this.activo = activo;
    }

    //Cambiar datos usuario
    public Usuario(String codigoUsuario, String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String direccion, String telefono, String email, Especialidad especialidad, Rol rol, String username, String passwordHash, boolean activo) {

        this.codigoUsuario = generaCodigoUsuario(rol, dni);
        this.nombre = nombre;
        this.dni = dni;
        this.fechaNacimiento = fechaNacimiento;
        this.edad = edad;
        this.sexo = sexo;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.especialidad = especialidad;
        this.rol = rol;
        this.username = username;
        this.passwordHash = passwordHash;
        this.activo = activo;
    }

    //Motodo que genera el codigo usuario
    private String generaCodigoUsuario(Rol rol, String dni){

        String codigoUser=""+rol.toString().charAt(0)+"_"+dni;
        return codigoUser;
    }

    //Metodo que crear un hash para el password
    public String crearPasswordHash(String key){
        String passwordHash;

        passwordHash= BCrypt.hashpw(key, BCrypt.gensalt());

        return passwordHash;
    }

    //Metodo para cambiar password
    public void cambiarPassword(String nuevaPassword) {
        this.passwordHash = crearPasswordHash(nuevaPassword);
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigoUsuario() {
        return codigoUsuario;
    }

    public void setCodigoUsuario(String codigoUsuario) {
        this.codigoUsuario = codigoUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
        this.codigoUsuario=generaCodigoUsuario(rol, dni);
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
        this.codigoUsuario=generaCodigoUsuario(rol, dni);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean getActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }



    @Override
    public String toString() {
        return "Usuario{" +

                ", codigoUsuario='" + codigoUsuario + '\'' +
                ", nombre='" + nombre + '\'' +
                ", dni='" + dni + '\'' +
                ", fechaNacimiento='" + fechaNacimiento + '\'' +
                ", edad='" + edad + '\'' +
                ", sexo='" + sexo + '\'' +
                ", direccion='" + direccion + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", especialidad='" + especialidad + '\'' +
                ", rol=" + rol +
//                ", username='" + username + '\'' +
//                ", password='" + password + '\'' +
                ", activo=" + activo +
                '}';
    }


}






