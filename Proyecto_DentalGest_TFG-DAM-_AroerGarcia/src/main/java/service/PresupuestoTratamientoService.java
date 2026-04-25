package service;

import dao.PresupuestoTratamientoDAO;
import modelo.PresupuestoTratamiento;

import java.sql.SQLException;
import java.util.List;

public class PresupuestoTratamientoService {

    private PresupuestoTratamientoDAO dao = new PresupuestoTratamientoDAO();

    public List<PresupuestoTratamiento> listarPorPresupuesto(int idPresupuesto) throws SQLException {
        return dao.listarPorPresupuesto(idPresupuesto);
    }

    public void eliminar(int id) throws SQLException {
        dao.eliminar(id);
    }

    public void modificar(PresupuestoTratamiento pt) throws SQLException {
        dao.modificar(pt);
    }
}
