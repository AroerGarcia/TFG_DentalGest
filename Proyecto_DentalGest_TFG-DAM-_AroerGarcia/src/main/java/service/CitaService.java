package service;

import dao.CitaDAO;
import javafx.scene.control.Alert;
import modelo.Cita;

import java.sql.SQLException;
import java.util.List;

//El service llama a dao
public class CitaService {

    private CitaDAO citaDAO;

    public CitaService() {
        citaDAO = new CitaDAO();
    }

    // REGISTRAR
    public void registrarCita(Cita c) throws Exception {

        if (c.getFecha() == null) {
            throw new Exception("La fecha es obligatoria");
        }

        if (c.getHoraInicio() == null || c.getHoraFin() == null) {
            throw new Exception("Las horas de la cita son obligatorias");
        }

        if (c.getHoraFin().isBefore(c.getHoraInicio())) {
            throw new Exception("La hora fin debe ser mayor que la hora inicio");
        }

        // Comprobar si hay solapamiento de cita para ese horario
        boolean solapada = citaDAO.existeSolapamiento(
                c.getIdDoctora(),
                c.getFecha(),
                c.getHoraInicio(),
                c.getHoraFin()
        );

        if (solapada) {
            mostrarAlerta("Cita solapada", "La doctora ya tiene una cita en ese horario");
            throw new Exception("La doctora ya tiene una cita en ese horario");
        }

        citaDAO.registrar(c);
    }

    // MODIFICAR
    public void modificarCita(Cita c) throws Exception {

        if (c.getFecha() == null) {
            throw new Exception("La fecha es obligatoria");
        }

        if (c.getHoraInicio() == null || c.getHoraFin() == null) {
            throw new Exception("Las horas de la cita son obligatorias");
        }

        if (c.getHoraFin().isBefore(c.getHoraInicio())) {
            throw new Exception("La hora fin debe ser mayor que la hora inicio");
        }

        // Comprobar si hay solapamiento de cita para ese horario
        boolean solapada = citaDAO.existeSolapamientoEdicion(
                c.getIdCita(),
                c.getIdDoctora(),
                c.getFecha(),
                c.getHoraInicio(),
                c.getHoraFin()
        );

        if (solapada) {
            mostrarAlerta("Cita solapada", "La doctora ya tiene una cita en ese horario");
            throw new Exception("La doctora ya tiene una cita en ese horario");
        }

        citaDAO.modificar(c);
    }

    // ELIMINAR
    public void eliminarCita(int idCita) throws SQLException {
        citaDAO.eliminar(idCita);
    }

    // BUSCAR
    public Cita buscarCita(int idCita) throws SQLException {
        return citaDAO.buscarPorId(idCita);
    }

    // LISTAR
    public List<Cita> listarCitas() throws SQLException {
        return citaDAO.listarAll();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }



}