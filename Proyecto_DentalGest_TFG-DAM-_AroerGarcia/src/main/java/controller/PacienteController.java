package controller;

import modelo.Paciente;
import modelo.Sexo;
import service.PacienteService;
import java.time.LocalDate;
import java.util.List;

//El controller llama a service y la vista
public class PacienteController {

    private PacienteService pacienteService;

    public PacienteController() {
        pacienteService = new PacienteService();
    }

    public void registrarPaciente(String nombre, String dni, LocalDate fechaNacimiento, int edad, String sexo, String alergias, String telefono, String email) throws Exception {

        Paciente p = new Paciente(nombre, dni, fechaNacimiento, edad, Sexo.valueOf(sexo), alergias, telefono, email);

        pacienteService.registrarPaciente(p);
    }

    public void modificarPaciente(String codigo, String nombre, String dni, LocalDate fechaNacimiento, int edad, String sexo, String alergias, String telefono, String email, String dniOriginal) throws Exception {

        Paciente p = new Paciente(codigo, nombre, dni, fechaNacimiento, edad, Sexo.valueOf(sexo), alergias, telefono, email);

        pacienteService.modificarPaciente(p, dniOriginal);
    }

    public void eliminarPaciente(String dni) throws Exception {
        pacienteService.eliminarPaciente(dni);
    }

    public Paciente buscarPaciente(String dni) throws Exception {
        return pacienteService.buscarPaciente(dni);
    }

    public Paciente buscarPacientePorId(int id) throws Exception {
        return pacienteService.buscarPacientePorId(id);
    }

    public List<Paciente> buscarCoincidencia(String coincidencia) throws Exception {
        return pacienteService.buscarCoincidencia(coincidencia);
    }

    public List<Paciente> listarTodos() throws Exception {
        return pacienteService.listarTodosPacientes();
    }

}