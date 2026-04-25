package controller;

import modelo.Factura;
import service.FacturaService;

import java.util.List;

public class FacturaController {

    private FacturaService service = new FacturaService();

    // REGISTRAR — devuelve el id generado
    public int registrar(Factura f) throws Exception {
        return service.registrar(f);
    }

    // MODIFICAR
    public void modificar(Factura f) throws Exception {
        service.modificar(f);
    }

    // ELIMINAR
    public void eliminar(int id) throws Exception {
        service.eliminar(id);
    }

    // BUSCAR por id
    public Factura buscarPorId(int id) throws Exception {
        return service.buscarPorId(id);
    }

    // BUSCAR por presupuesto
    public Factura buscarPorPresupuesto(int idPresupuesto) throws Exception {
        return service.buscarPorPresupuesto(idPresupuesto);
    }

    // LISTAR TODOS
    public List<Factura> listarTodos() throws Exception {
        return service.listarTodos();
    }
}
