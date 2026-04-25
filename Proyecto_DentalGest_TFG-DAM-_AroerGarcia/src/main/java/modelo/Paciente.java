package modelo;

import java.time.LocalDate;
import java.util.Date;

//El paciente define el objeto y delimita la entidad para la bbdd
public class Paciente {


    private int idPaciente;
    private String codigoPaciente;
    private String nombre;
    private String dni;
    private LocalDate fechaNacimiento;
    private int edad;
    private Sexo sexo;
    private String alergias;
    private String telefono;
    private String email;

    //Constructorres
    public Paciente() {
    }

    public Paciente(String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String alergias, String telefono, String email) {

        this.codigoPaciente = generarCodigoPaciente(dni);
        this.nombre = nombre;
        this.dni = dni;
        this.fechaNacimiento = fechaNacimiento;
        this.edad = edad;
        this.sexo = sexo;
        this.alergias = alergias;
        this.telefono = telefono;
        this.email = email;

    }

    //public Paciente(String codigoPaciente, String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String alergias, String telefono, String email) {
    public Paciente(String codigoPaciente, String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String alergias, String telefono, String email) {

        this(nombre, dni, fechaNacimiento, edad, sexo, alergias, telefono, email); // llama al constructor con estos parametros
        this.codigoPaciente = codigoPaciente;


    }

    //public Paciente(String codigoPaciente, String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String alergias, String telefono, String email) {
    public Paciente(int idPaciente, String codigoPaciente, String nombre, String dni, LocalDate fechaNacimiento, int edad, Sexo sexo, String alergias, String telefono, String email) {

        this(nombre, dni, fechaNacimiento, edad, sexo, alergias, telefono, email); // llama al constructor con estos parametros
        this.codigoPaciente = codigoPaciente;
        this.idPaciente = idPaciente;

    }

    //Motodo que genera el codigo paciente
    private String generarCodigoPaciente(String dni){

        String codigoPaciente="P"+"_"+dni;
        return codigoPaciente;
    }


    //GETTER / SETTER
    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getCodigoPaciente() {
        return codigoPaciente;
    }

    public void setCodigoPaciente(String codigoPaciente) {
        this.codigoPaciente = codigoPaciente;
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
        this.codigoPaciente = generarCodigoPaciente(dni);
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

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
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



    @Override
    public String toString() {
        return "Paciente{" +

                ", codigo_paciente='" + codigoPaciente + '\'' +
                ", nombre='" + nombre + '\'' +
                ", dni='" + dni + '\'' +
                ", fechaNacimiento='" + fechaNacimiento + '\'' +
                ", edad='" + edad + '\'' +
                ", sexo='" + sexo + '\'' +
                ", alergias='" + alergias + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +

                '}';
    }
}
