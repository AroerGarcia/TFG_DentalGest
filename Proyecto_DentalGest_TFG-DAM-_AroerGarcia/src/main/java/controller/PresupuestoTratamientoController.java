package controller;

import modelo.PresupuestoTratamiento;
import service.PresupuestoTratamientoService;

import java.util.List;

public class PresupuestoTratamientoController {

    private PresupuestoTratamientoService service = new PresupuestoTratamientoService();

    public List<PresupuestoTratamiento> listarPorPresupuesto(int idPresupuesto) throws Exception {
        return service.listarPorPresupuesto(idPresupuesto);
    }

    public void eliminar(int id) throws Exception {
        service.eliminar(id);
    }

    public void modificar(PresupuestoTratamiento pt) throws Exception {
        service.modificar(pt);
    }
}
