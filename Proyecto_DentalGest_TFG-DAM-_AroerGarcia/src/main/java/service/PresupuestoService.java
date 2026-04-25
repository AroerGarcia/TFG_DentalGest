package service;

import dao.PresupuestoDAO;
import modelo.Presupuesto;

import java.sql.SQLException;
import java.util.List;

public class PresupuestoService {

    private PresupuestoDAO dao = new PresupuestoDAO();

    // REGISTRAR
    public int registrar(Presupuesto p) throws Exception {
        if (p.getTratamientos() == null || p.getTratamientos().isEmpty()) {
            throw new Exception("El presupuesto debe tener al menos un tratamiento.");
        }
        return dao.registrar(p);
    }

    // MODIFICAR
    public void modificar(Presupuesto p) throws Exception {
        dao.modificar(p);
    }

    // ELIMINAR
    public void eliminar(int id) throws Exception {
        dao.eliminar(id);
    }

    // BUSCAR por id
    public Presupuesto buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    // LISTAR por paciente
    public List<Presupuesto> listarPorPaciente(int idPaciente) throws SQLException {
        return dao.listarPorPaciente(idPaciente);
    }

    // LISTAR TODOS
    public List<Presupuesto> listarTodos() throws SQLException {
        return dao.listarAll();
    }
}
