package modelo;

public class Historial {

    private int id;
    private int idPaciente;
    private int idCita;
    private int idTratamiento;
    private PiezaDental piezaDental;
    private String observaciones;


    //Constructores
    public Historial() {
    }

    public Historial(int idPaciente, int idCita, int idTratamiento, PiezaDental piezaDental, String observaciones) {
        this.idPaciente = idPaciente;
        this.idCita = idCita;
        this.idTratamiento = idTratamiento;
        this.piezaDental = piezaDental;
        this.observaciones = observaciones;
    }

    //Motodo que transforma a String un enum
    private String generaPiezaDental(PiezaDental piezaDental){

        String nombrePiezaDental=piezaDental.toString();
        return nombrePiezaDental;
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

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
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

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    @Override
    public String toString() {
        return "Historial{" +
                "idPaciente=" + idPaciente +
                ", idCita=" + idCita +
                ", idTratamiento=" + idTratamiento +
                ", piezaDental=" + piezaDental +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}
