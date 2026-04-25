package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Cita {

    private int idCita;
    private int idPaciente;
    private int idDoctora;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private EstadoCita estado;
    private String observaciones;

    //Constructores
    public Cita() {
    }

    // Constructor para crear cita
    public Cita(int idPaciente, int idDoctora, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, EstadoCita estado, String observaciones) {
        this.idPaciente = idPaciente;
        this.idDoctora = idDoctora;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
        this.observaciones = observaciones;
    }

    // Constructor completo
    public Cita(int idCita, int idPaciente, int idDoctora, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, EstadoCita estado, String observaciones) {

        this(idPaciente,idDoctora,fecha,horaInicio,horaFin,estado,observaciones);
        this.idCita = idCita;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public int getIdDoctora() {
        return idDoctora;
    }

    public void setIdDoctora(int idDoctora) {
        this.idDoctora = idDoctora;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    @Override
    public String toString() {
        return "Cita{" +
                "idCita=" + idCita +
                "idPaciente=" + idPaciente +
                ", idDoctora=" + idDoctora +
                ", fecha=" + fecha +
                ", horaInicio=" + horaInicio +
                ", horaFin=" + horaFin +
                ", estado=" + estado +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}
