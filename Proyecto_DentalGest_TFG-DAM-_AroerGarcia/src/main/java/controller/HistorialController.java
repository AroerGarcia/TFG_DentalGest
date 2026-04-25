package controller;

import modelo.Historial;
import service.HistorialService;

import java.util.List;

//Puente entre Vista y Service.
public class HistorialController {

    private HistorialService historialService = new HistorialService();

    public void registrar(Historial h) throws Exception {
        historialService.registrar(h);
    }

    public void modificar(Historial h) throws Exception {
        historialService.modificar(h);
    }

    public void eliminar(int id) throws Exception {
        historialService.eliminar(id);
    }

    public List<Historial> buscarPorPaciente(String texto) throws Exception {
        return historialService.buscarPaciente(texto);
    }

    public List<String[]> obtenerHistorialVista(String dniPaciente) throws Exception {
        return historialService.obtenerHistorialVista(dniPaciente);
    }

    public List<Historial> listarTodos() throws Exception {
        return historialService.listarTodos();
    }
}
