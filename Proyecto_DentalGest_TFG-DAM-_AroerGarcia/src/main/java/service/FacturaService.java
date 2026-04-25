package service;

import dao.FacturaDAO;
import modelo.Factura;

import java.sql.SQLException;
import java.util.List;

public class FacturaService {

    private FacturaDAO dao = new FacturaDAO();

    // REGISTRAR
    public int registrar(Factura f) throws Exception {
        if (f.getEstadoPago() == null) {
            throw new Exception("El estado de pago es obligatorio.");
        }
        if (f.getMetodoPago() == null) {
            throw new Exception("El método de pago es obligatorio.");
        }
        return dao.registrar(f);
    }

    // MODIFICAR
    public void modificar(Factura f) throws Exception {
        dao.modificar(f);
    }

    // ELIMINAR
    public void eliminar(int id) throws Exception {
        dao.eliminar(id);
    }

    // BUSCAR por id
    public Factura buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    // BUSCAR por presupuesto
    public Factura buscarPorPresupuesto(int idPresupuesto) throws SQLException {
        return dao.buscarPorPresupuesto(idPresupuesto);
    }

    // LISTAR TODOS
    public List<Factura> listarTodos() throws SQLException {
        return dao.listarAll();
    }
}
