package controller;

import modelo.Cita;
import modelo.EstadoCita;
import service.CitaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

//El controller llama a service y la vista
public class CitaController {

    private CitaService citaService;

    public CitaController(){
        citaService = new CitaService();
    }

    public void registrarCita(int idPaciente, int idDoctora, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String estado, String observaciones) throws Exception {

        Cita c = new Cita(idPaciente,idDoctora,fecha,horaInicio,horaFin, EstadoCita.valueOf(estado),observaciones);

        citaService.registrarCita(c);
    }

    public void modificarCita(int idCita, int idPaciente, int idDoctora, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String estado, String observaciones) throws Exception {

        Cita c = new Cita(idCita,idPaciente,idDoctora,fecha,horaInicio,horaFin, EstadoCita.valueOf(estado),observaciones);

        citaService.modificarCita(c);
    }

    public void eliminarCita(int idCita) throws Exception{
        citaService.eliminarCita(idCita);
    }

    public Cita buscarCita(int idCita) throws Exception {
        return citaService.buscarCita(idCita);
    }

    public List<Cita> listarCitas() throws Exception{
        return citaService.listarCitas();
    }
}
