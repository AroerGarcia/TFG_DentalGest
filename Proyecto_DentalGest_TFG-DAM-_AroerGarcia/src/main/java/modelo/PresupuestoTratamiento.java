package modelo;

public class PresupuestoTratamiento {

    private int id;
    private int idPresupuesto;
    private int idTratamiento;
    private PiezaDental piezaDental;
    private String observaciones;
    private double precioAplicado;

    private String nombreTratamiento;

    public PresupuestoTratamiento() {}

    public PresupuestoTratamiento(int idTratamiento, PiezaDental piezaDental, double precioAplicado) {
        this.idTratamiento = idTratamiento;
        this.piezaDental = piezaDental;
        this.precioAplicado = precioAplicado;
    }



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

    public int getIdTratamiento() {
        return idTratamiento;
    }

    public void setIdTratamiento(int idTratamiento) {
        this.idTratamiento = idTratamiento;
    }

    public PiezaDental getPiezaDental() {
        return piezaDental;
    }

    public void setPiezaDental(PiezaDental piezaDental) {
        this.piezaDental = piezaDental;
    }

    public double getPrecioAplicado() {
        return precioAplicado;
    }

    public void setPrecioAplicado(double precioAplicado) {
        this.precioAplicado = precioAplicado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getNombreTratamiento() { return nombreTratamiento; }

    public void setNombreTratamiento(String nombreTratamiento) { this.nombreTratamiento = nombreTratamiento; }

    @Override
    public String toString() {
        return "PresupuestoTratamiento{" +
//                "id=" + id +
                ", idPresupuesto=" + idPresupuesto +
                ", idTratamiento=" + idTratamiento +
                ", piezaDental='" + piezaDental + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", precioAplicado=" + precioAplicado +
                '}';
    }
}
