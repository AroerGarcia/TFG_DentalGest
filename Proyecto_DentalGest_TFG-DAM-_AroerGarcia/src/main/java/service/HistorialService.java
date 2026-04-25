package service;

import dao.HistorialDAO;
import modelo.Historial;

import java.util.List;


//Llama al DAO
public class HistorialService {

    private HistorialDAO dao = new HistorialDAO();

    public void registrar(Historial h) throws Exception {
        dao.registrar(h);
    }

    public void modificar(Historial h) throws Exception {
        dao.modificar(h);
    }

    public void eliminar(int id) throws Exception {
        dao.eliminar(id);
    }

    public List<Historial> buscarPaciente(String texto) throws Exception {
        return dao.buscarPaciente(texto);
    }

    public List<String[]> obtenerHistorialVista(String dniPaciente) throws Exception {
        return dao.obtenerHistorialVista(dniPaciente);
    }

    public List<Historial> listarTodos() throws Exception {
        return dao.listarAll();
    }
}