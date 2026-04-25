package dao;

import bbdd.ConexionBD;
import modelo.Presupuesto;
import modelo.PresupuestoTratamiento;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PresupuestoDAO {

    private static final String INSERT_SQL =
            "INSERT INTO presupuesto (paciente_id, fecha, observaciones, total) VALUES (?,?,?,?) RETURNING id";

    private static final String UPDATE_SQL =
            "UPDATE presupuesto SET observaciones=?, total=? WHERE id=?";

    private static final String DELETE_SQL =
            "DELETE FROM presupuesto WHERE id=?";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, paciente_id, fecha, observaciones, total FROM presupuesto WHERE id=?";

    private static final String SELECT_BY_PACIENTE_SQL =
            "SELECT id, paciente_id, fecha, observaciones, total FROM presupuesto WHERE paciente_id=? ORDER BY fecha DESC";

    private static final String SELECT_ALL_SQL =
            "SELECT id, paciente_id, fecha, observaciones, total FROM presupuesto ORDER BY id DESC";

    private static final String INSERT_TRATAMIENTO_SQL =
            "INSERT INTO presupuesto_tratamiento (presupuesto_id, tratamiento_id, pieza_dental, observaciones, precio_aplicado) VALUES (?,?,?,?,?)";

    // REGISTRAR presupuesto + sus tratamientos en una transacción
    public int registrar(Presupuesto p) throws SQLException {

        Connection con = ConexionBD.getConnection();

        try {
            con.setAutoCommit(false); // ← inicio transacción

            // 1. Insertar presupuesto y obtener el id generado
            int idGenerado;
            try (PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
                ps.setInt(1, p.getIdPaciente());
                ps.setDate(2, Date.valueOf(LocalDate.now()));
                ps.setString(3, p.getObservaciones());
                ps.setDouble(4, p.getTotal());

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    idGenerado = rs.getInt("id");
                }
            }

            // 2. Insertar cada tratamiento asociado
            try (PreparedStatement ps = con.prepareStatement(INSERT_TRATAMIENTO_SQL)) {
                for (PresupuestoTratamiento pt : p.getTratamientos()) {
                    ps.setInt(1, idGenerado);
                    ps.setInt(2, pt.getIdTratamiento());
                    ps.setString(3, pt.getPiezaDental().name());
                    ps.setString(4, pt.getObservaciones());
                    ps.setDouble(5, pt.getPrecioAplicado());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            con.commit(); // ← confirmar transacción
            return idGenerado;

        } catch (SQLException e) {
            con.rollback(); // ← revertir si hay error
            throw e;
        } finally {
            con.setAutoCommit(true);
            con.close();
        }
    }

    // MODIFICAR observaciones y total
    public void modificar(Presupuesto p) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, p.getObservaciones());
            ps.setDouble(2, p.getTotal());
            ps.setInt(3, p.getId());

            ps.executeUpdate();
        }
    }

    // ELIMINAR (CASCADE elimina también presupuesto_tratamiento)
    public void eliminar(int id) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // BUSCAR por id
    public Presupuesto buscarPorId(int id) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    // LISTAR por paciente
    public List<Presupuesto> listarPorPaciente(int idPaciente) throws SQLException {
        List<Presupuesto> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_PACIENTE_SQL)) {

            ps.setInt(1, idPaciente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    // LISTAR TODOS
    public List<Presupuesto> listarAll() throws SQLException {
        List<Presupuesto> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Presupuesto mapear(ResultSet rs) throws SQLException {
        Presupuesto p = new Presupuesto();
        p.setId(rs.getInt("id"));
        p.setIdPaciente(rs.getInt("paciente_id"));
        p.setFecha(rs.getDate("fecha").toLocalDate());
        p.setObservaciones(rs.getString("observaciones"));
        p.setTotal(rs.getDouble("total"));
        return p;
    }
}
