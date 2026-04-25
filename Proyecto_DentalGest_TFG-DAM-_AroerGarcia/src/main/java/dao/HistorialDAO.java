package dao;

import bbdd.ConexionBD;
import modelo.Historial;
import modelo.PiezaDental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistorialDAO {


    //CONSULTAS SQL (Molde de las consultas)
    //Insertar historial
    private static final String INSERT_SQL =
            "INSERT INTO historial (paciente_id, cita_id, tratamiento_id, pieza_dental,  observaciones) VALUES (?,?,?,?,?)";

    //Modificar historial
    private static final String UPDATE_SQL =
            //"UPDATE historial SET tratamiento_id=?, pieza_dental=?, observaciones=? WHERE cita_id=?";
            "UPDATE historial SET tratamiento_id=?, pieza_dental=?, observaciones=? WHERE id=?";

    //Eliminar historial
    private static final String DELETE_SQL =
            //"DELETE FROM historial WHERE cita_id=?";
            "DELETE FROM historial WHERE id=?";

    //Buscar historial por cita_id
    private static final String SELECT_BY_CITA_SQL =
            "SELECT paciente_id, cita_id, tratamiento_id, pieza_dental, observaciones " +
            "FROM historial " +
            "WHERE cita_id=?";

    //Buscar historial por coincidencia (paciente_id, dni, nombre)
    private static final String SEARCH_BY_PACIENTE_SQL =
        "SELECT h.paciente_id, p.nombre AS nombre_paciente, p.dni, c.doctora_id, u.nombre AS nombre_usuario, h.cita_id, c.fecha, h.tratamiento_id, h.pieza_dental, t.nombre AS tratamiento, h.observaciones " +
        " FROM historial h " +
        "JOIN paciente p ON h.paciente_id = p.id " +
        "JOIN cita c ON h.cita_id = c.id " +
        "JOIN usuario u ON c.doctora_id = u.id " +
        "JOIN tratamiento t ON h.tratamiento_id = t.id " +
        "WHERE p.dni = ? OR p.nombre ILIKE ? OR CAST(h.paciente_id AS TEXT) ILIKE ? OR p.dni ILIKE ? " +
        "ORDER BY c.fecha DESC";

    //Listar todos los historiales
    private static final String SELECT_ALL_SQL =
            "SELECT paciente_id, cita_id, tratamiento_id, pieza_dental, observaciones FROM historial ORDER BY cita_id DESC";


    //REGISTRAR
    public void registrar(Historial h) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(INSERT_SQL)) {

            ps.setInt(1, h.getIdPaciente());
            ps.setInt(2, h.getIdCita());
            ps.setInt(3, h.getIdTratamiento());
            ps.setString(4, h.getPiezaDental().toString());
            ps.setString(5, h.getObservaciones());

            ps.executeUpdate();
        }
    }

    //MODIFICAR
    public void modificar(Historial h) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(UPDATE_SQL)) {

            ps.setInt(1, h.getIdTratamiento());
            ps.setString(2, h.getPiezaDental().toString());
            ps.setString(3, h.getObservaciones());
            ps.setInt(4, h.getId());

            ps.executeUpdate();
        }
    }


    //ELIMINAR
    public void eliminar(int idCita) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, idCita);

            ps.executeUpdate();
        }
    }


    //BUSCAR (por cita)
    public Historial buscarPorCita(int idCita) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SELECT_BY_CITA_SQL)) {

            ps.setInt(1, idCita); // Asignamos el id al parámetro ?


            try (ResultSet rs = ps.executeQuery()) {
                // executeQuery() devuelve un ResultSet ↔ una tabla virtual con las filas devueltas.

                if (rs.next()) {
                    // Convertir String a enum
                    PiezaDental pieza = PiezaDental.valueOf(rs.getString("pieza_dental"));

                    return new Historial(
                        //rs.getInt("id"),
                        rs.getInt("paciente_id"),
                        rs.getInt("cita_id"),
                        rs.getInt("tratamiento_id"),
                        pieza,
                        rs.getString("observaciones")

                    );

                }
            }
        }

        return null;
    }

    // Historial por DNI
    public List<String[]> obtenerHistorialVista(String dniPaciente) throws SQLException {

        List<String[]> lista = new ArrayList<>();

        String SQL =
                "SELECT h.id AS historial_id, h.tratamiento_id, c.id AS cita_id, c.fecha, u.nombre AS doctora, t.nombre AS tratamiento, " +
                        "t.precio, h.pieza_dental, h.observaciones " +
                        "FROM cita c " +
                        "JOIN paciente p ON c.paciente_id = p.id " +
                        "JOIN usuario u ON c.doctora_id = u.id " +
                        "LEFT JOIN historial h ON h.cita_id = c.id " +
                        "LEFT JOIN tratamiento t ON h.tratamiento_id = t.id " +
                        "WHERE p.dni = ? " +
                        "ORDER BY c.fecha DESC";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, dniPaciente);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String[] fila = new String[9];

                    fila[0] = rs.getString("historial_id");
                    fila[1] = rs.getString("tratamiento_id");
                    fila[2] = rs.getString("cita_id");
                    fila[3] = rs.getString("fecha");
                    fila[4] = rs.getString("doctora");
                    fila[5] = rs.getString("tratamiento");
                    fila[6] = rs.getString("precio");
                    fila[7] = rs.getString("pieza_dental");
                    fila[8] = rs.getString("observaciones");

                    lista.add(fila);
                }
            }
        }

        return lista;
    }


    //BUSCAR (por paciente)
    public List<Historial> buscarPaciente(String textoBusqueda) throws SQLException {

        List<Historial> listaResultado = new ArrayList<>();

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SEARCH_BY_PACIENTE_SQL)) {

            String criterio = "%" + textoBusqueda + "%";

            ps.setString(1, textoBusqueda);
            ps.setString(2, criterio);
            ps.setString(3, criterio);
            ps.setString(4, criterio);


            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Historial h = new Historial();

                    h.setIdPaciente(rs.getInt("paciente_id"));
                    h.setIdCita(rs.getInt("cita_id"));
                    h.setIdTratamiento(rs.getInt("tratamiento_id"));
                    h.setPiezaDental(PiezaDental.valueOf(rs.getString("pieza_dental")));
                    h.setObservaciones(rs.getString("observaciones"));
                    listaResultado.add(h);
                }
            }
        }

        return listaResultado;
    }


    //LISTAR TODOS
    public List<Historial> listarAll() throws SQLException {

        List<Historial> listaResultado = new ArrayList<>();

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Historial h = new Historial();

                h.setId(rs.getInt("id"));
                h.setIdPaciente(rs.getInt("paciente_id"));
                h.setIdCita(rs.getInt("cita_id"));
                h.setIdTratamiento(rs.getInt("tratamiento_id"));
                h.setPiezaDental(PiezaDental.valueOf(rs.getString("pieza_dental")));
                h.setObservaciones(rs.getString("observaciones"));

                listaResultado.add(h);
            }

            return listaResultado;
        }
    }


}
