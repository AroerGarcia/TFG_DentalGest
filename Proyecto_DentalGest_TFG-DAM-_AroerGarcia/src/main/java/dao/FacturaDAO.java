package dao;

import bbdd.ConexionBD;
import modelo.EstadoPago;
import modelo.Factura;
import modelo.MetodoPago;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaDAO {

    private static final String INSERT_SQL =
            "INSERT INTO factura (presupuesto_id, fecha, observaciones, total, estado_pago, metodo_pago) VALUES (?,CURRENT_DATE,?,?,?,?)";

    private static final String UPDATE_SQL =
            "UPDATE factura SET observaciones=?, total=?, estado_pago=?, metodo_pago=? WHERE id=?";

    private static final String DELETE_SQL =
            "DELETE FROM factura WHERE id=?";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, presupuesto_id, fecha, observaciones, total, estado_pago, metodo_pago, fecha_pago FROM factura WHERE id=?";

    private static final String SELECT_BY_PRESUPUESTO_SQL =
            "SELECT id, presupuesto_id, fecha, observaciones, total, estado_pago, metodo_pago, fecha_pago FROM factura WHERE presupuesto_id=?";

    private static final String SELECT_ALL_SQL =
            "SELECT id, presupuesto_id, fecha, observaciones, total, estado_pago, metodo_pago, fecha_pago FROM factura ORDER BY id DESC";

    // REGISTRAR
    public int registrar(Factura f) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, f.getIdPresupuesto());
            ps.setString(2, f.getObservaciones());
            ps.setDouble(3, f.getTotal());
            ps.setString(4, f.getEstadoPago().name());
            ps.setString(5, f.getMetodoPago().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // MODIFICAR
    public void modificar(Factura f) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, f.getObservaciones());
            ps.setDouble(2, f.getTotal());
            ps.setString(3, f.getEstadoPago().name());
            ps.setString(4, f.getMetodoPago().name());
            ps.setInt(5, f.getId());

            ps.executeUpdate();
        }
    }

    // ELIMINAR
    public void eliminar(int id) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // BUSCAR por id
    public Factura buscarPorId(int id) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // BUSCAR por presupuesto
    public Factura buscarPorPresupuesto(int idPresupuesto) throws SQLException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_PRESUPUESTO_SQL)) {

            ps.setInt(1, idPresupuesto);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // LISTAR TODOS
    public List<Factura> listarAll() throws SQLException {
        List<Factura> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Factura mapear(ResultSet rs) throws SQLException {
        Factura f = new Factura();
        f.setId(rs.getInt("id"));
        f.setIdPresupuesto(rs.getInt("presupuesto_id"));
        f.setFecha(rs.getDate("fecha").toLocalDate());
        f.setObservaciones(rs.getString("observaciones"));
        f.setTotal(rs.getDouble("total"));
        f.setEstadoPago(EstadoPago.valueOf(rs.getString("estado_pago")));
        f.setMetodoPago(MetodoPago.valueOf(rs.getString("metodo_pago")));
        if (rs.getTimestamp("fecha_pago") != null) {
            f.setFechaPago(rs.getTimestamp("fecha_pago").toLocalDateTime());
        }
        return f;
    }
}
