package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Factura {

    private int id;
    private int idPresupuesto;
    private LocalDate fecha;
    private String observaciones;
    private double total;

    private EstadoPago estadoPago;
    private MetodoPago metodoPago;
    private LocalDateTime fechaPago;

    private String nombrePaciente;

    public Factura() {}

    public Factura(int idPresupuesto, double total) {
        this.idPresupuesto = idPresupuesto;
        this.total = total;
    }



    public String getNombrePaciente() { return nombrePaciente; }

    public void setNombrePaciente(String nombrePaciente) { this.nombrePaciente = nombrePaciente; }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPresupuesto() {
        return idPresupuesto;
    }

    public void setIdPresupuesto(int idPresupuesto) {
        this.idPresupuesto = idPresupuesto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public EstadoPago getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(EstadoPago estadoPago) {
        this.estadoPago = estadoPago;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    @Override
    public String toString() {
        return "Factura{" +
//                "id=" + id +
                ", idPresupuesto=" + idPresupuesto +
                ", fecha=" + fecha +
                ", observaciones='" + observaciones + '\'' +
                ", total=" + total +
                ", estadoPago='" + estadoPago + '\'' +
                ", metodoPago='" + metodoPago + '\'' +
                ", fechaPago=" + fechaPago +
                '}';
    }
}
