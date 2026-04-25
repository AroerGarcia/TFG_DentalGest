package service;

import dao.PacienteDAO;
import javafx.scene.control.Alert;
import modelo.Paciente;

import java.sql.SQLException;
import java.util.List;

//El service llama a dao
public class PacienteService {

    private PacienteDAO pacienteDAO;

    public PacienteService() {
        this.pacienteDAO = new PacienteDAO();
    }

    // REGISTRAR
    public void registrarPaciente(Paciente p) throws Exception {

        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new Exception("El nombre del paciente es obligatorio");
        }

        if (p.getDni() == null || p.getDni().isBlank()) {
            throw new Exception("El DNI es obligatorio");
        }


        //Comprobar si un pacientes está duplicado
        Paciente existente = pacienteDAO.buscarPorDNI(p.getDni());

        if (existente != null) {
            mostrarAlerta("Paciente duplicado", "Ya existe un paciente con DNI " + p.getDni());
            throw new Exception("Ya existe un paciente con ese DNI");
        }

        pacienteDAO.registrar(p);
    }

    // MODIFICAR
    public void modificarPaciente(Paciente p, String dniOriginal) throws Exception {

        if (p.getDni() == null || p.getDni().isBlank()) {
            mostrarAlerta("Faltan datos", "El DNI del paciente es obligatorio");
            throw new Exception("El DNI es obligatorio");
        }

        pacienteDAO.modificar(p, dniOriginal);
    }

    // ELIMINAR
    public void eliminarPaciente(String dni) throws SQLException {
        pacienteDAO.eliminar(dni);
    }

    // BUSCAR POR DNI
    public Paciente buscarPaciente(String dni) throws SQLException {
        return pacienteDAO.buscarPorDNI(dni);
    }

    // BUSCAR POR ID
    public Paciente buscarPacientePorId(int id) throws SQLException {
        return pacienteDAO.buscarPorId(id);
    }

    // BUSCAR POR COINCIDENCIA
    public List<Paciente> buscarCoincidencia(String coincidencia) throws SQLException {
        return pacienteDAO.buscar(coincidencia);
    }

    // LISTAR TODOS LOS PACIENTES
    public List<Paciente> listarTodosPacientes() throws SQLException {
        return pacienteDAO.listarAll();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
