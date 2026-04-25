package controller;

import modelo.Tratamiento;
import service.TratamientoService;

import java.util.List;

// El controller llama a service y a la vista
public class TratamientoController {

    private TratamientoService tratamientoService;

    public TratamientoController() {
        tratamientoService = new TratamientoService();
    }

    // REGISTRAR TRATAMIENTO
    public void registrarTratamiento(String nombre, String descripcion, double precio) throws Exception {

        Tratamiento t = new Tratamiento(nombre, descripcion, precio);

        tratamientoService.registrarTratamiento(t);
    }

    // MODIFICAR TRATAMIENTO
    public void modificarTratamiento(String nombre, String descripcion, double precio, String nombreOriginal) throws Exception {

        Tratamiento t = new Tratamiento(nombre, descripcion, precio);

        tratamientoService.modificarTratamiento(t, nombreOriginal);
    }

    // ELIMINAR TRATAMIENTO
    public void eliminarTratamiento(String nombre) throws Exception {
        tratamientoService.eliminarTratamiento(nombre);
    }

    // BUSCAR POR NOMBRE
    public Tratamiento buscarTratamiento(String nombre) throws Exception {
        return tratamientoService.buscarTratamiento(nombre);
    }

    // BUSCAR POR COINCIDENCIA
    public List<Tratamiento> buscarCoincidencia(String texto) throws Exception {
        return tratamientoService.buscarCoincidencia(texto);
    }

    // LISTAR TODOS
    public List<Tratamiento> listarTodos() throws Exception {
        return tratamientoService.listarTodosTratamientos();
    }
}