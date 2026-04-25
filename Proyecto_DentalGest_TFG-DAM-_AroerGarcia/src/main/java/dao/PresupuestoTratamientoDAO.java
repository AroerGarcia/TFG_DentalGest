package dao;

import bbdd.ConexionBD;
import modelo.PiezaDental;
import modelo.PresupuestoTratamiento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PresupuestoTratamientoDAO {

    private static final String SELECT_BY_PRESUPUESTO_SQL =
            "SELECT pt.id, pt.presupuesto_id, pt.tratamiento_id, pt.pieza_dental, pt.observaciones, pt.precio_aplicado, " +
                    "t.nombre AS tratamiento_nombre " +
                    "FROM presupuesto_tratamiento pt " +
                    "JOIN tratamiento t ON pt.tratamiento_id = t.id " +
                    "WHERE pt.presupuesto_id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM presupuesto_tratamiento WHERE id=?";

    private static final String UPDATE_SQL =
            "UPDATE presupuesto_tratamiento SET tratamiento_id=?, pieza_dental=?, observaciones=?, precio_aplicado=? WHERE id=?";

    // LISTAR tratamientos de un presupuesto
    public List<PresupuestoTratamiento> listarPorPresupuesto(int idPresupuesto) throws SQLException {

        List<PresupuestoTratamiento> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_PRESUPUESTO_SQL)) {

            ps.setInt(1, idPresupuesto);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PresupuestoTratamiento pt = new PresupuestoTratamiento();
                    pt.setId(rs.getInt("id"));
                    pt.setNombreTratamiento(rs.getString("tratamiento_nombre"));
                    pt.setIdPresupuesto(rs.getInt("presupuesto_id"));
                    pt.setIdTratamiento(rs.getInt("tratamiento_id"));
                    pt.setPiezaDental(PiezaDental.valueOf(rs.getString("pieza_dental")));
                    pt.setObservaciones(rs.getString("observaciones"));
                    pt.setPrecioAplicado(rs.getDouble("precio_aplicado"));
                    lista.add(pt);
                }
            }
        }
        return lista;
    }

    // ELIMINAR un tratamiento del presupuesto
    public void eliminar(int id) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // MODIFICAR un tratamiento del presupuesto
    public void modificar(PresupuestoTratamiento pt) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setInt(1, pt.getIdTratamiento());
            ps.setString(2, pt.getPiezaDental().name());
            ps.setString(3, pt.getObservaciones());
            ps.setDouble(4, pt.getPrecioAplicado());
            ps.setInt(5, pt.getId());

            ps.executeUpdate();
        }
    }
}
