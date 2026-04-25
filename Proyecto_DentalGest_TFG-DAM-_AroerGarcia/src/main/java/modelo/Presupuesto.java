package modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Presupuesto {

    private int id;
    private int idPaciente;
    private LocalDate fecha;
    private String observaciones;
    private double total;

    private List<PresupuestoTratamiento> tratamientos = new ArrayList<>();;

    public Presupuesto() {}

    public Presupuesto(int idPaciente, String observaciones) {
        this.idPaciente = idPaciente;
        this.observaciones = observaciones;
    }

    //GETTER Y SETTER

    public List<PresupuestoTratamiento> getTratamientos() {
        return tratamientos;
    }

    public void setTratamientos(List<PresupuestoTratamiento> tratamientos) {
        this.tratamientos = tratamientos;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }


    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }


    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }


    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }



    @Override
    public String toString() {
        return "Presupuesto{" +
//                "id=" + id +
                ", pacienteId=" + idPaciente +
                ", fecha=" + fecha +
                ", observaciones='" + observaciones + '\'' +
                ", total=" + total +
                '}';
    }
}