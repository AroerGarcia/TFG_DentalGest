package controller;

import modelo.Presupuesto;
import service.PresupuestoService;

import java.util.List;

public class PresupuestoController {

    private PresupuestoService service = new PresupuestoService();

    // REGISTRAR — devuelve el id generado
    public int registrar(Presupuesto p) throws Exception {
        return service.registrar(p);
    }

    // MODIFICAR
    public void modificar(Presupuesto p) throws Exception {
        service.modificar(p);
    }

    // ELIMINAR
    public void eliminar(int id) throws Exception {
        service.eliminar(id);
    }

    // BUSCAR por id
    public Presupuesto buscarPorId(int id) throws Exception {
        return service.buscarPorId(id);
    }

    // LISTAR por paciente
    public List<Presupuesto> listarPorPaciente(int idPaciente) throws Exception {
        return service.listarPorPaciente(idPaciente);
    }

    // LISTAR TODOS
    public List<Presupuesto> listarTodos() throws Exception {
        return service.listarTodos();
    }
}
