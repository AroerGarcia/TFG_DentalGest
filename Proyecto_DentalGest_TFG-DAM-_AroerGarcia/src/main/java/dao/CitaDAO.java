package dao;

import bbdd.ConexionBD;
import modelo.Cita;
import modelo.EstadoCita;


import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

//El dao llama a bbdd
public class CitaDAO {

    //CONSULTAS SQL (Molde de las consultas)
    //Insertar cita
    private static final String INSERT_SQL =
            "INSERT INTO cita (paciente_id, doctora_id, fecha, hora_inicio, hora_fin, estado, observaciones) VALUES (?,?,?,?,?,?,?)";

    //Modificar cita
    private static final String UPDATE_SQL =
            "UPDATE cita SET paciente_id=?, doctora_id=?, fecha=?, hora_inicio=?, hora_fin=?, estado=?, observaciones=? WHERE id=?";

    //Eliminar cita
    private static final String DELETE_SQL =
            "DELETE FROM cita WHERE id=?";

    //Buscar cita por id
    private static final String SELECT_BY_ID =
            //"SELECT * FROM cita WHERE id=?";
            "SELECT id, paciente_id, doctora_id, fecha, hora_inicio, hora_fin, estado, observaciones " +
                    "FROM cita " +
                    "WHERE id=?";

    //Buscar cita por coincidencia (paciente_id, doctora_id, fecha, hora_inicio, hora_fin, estado o observaciones)
    private static final String SEARCH_SQL =
            "SELECT c.id, c.paciente_id, c.doctora_id, c.fecha, c.hora_inicio, c.hora_fin, c.estado, c.observaciones " +
                    "FROM cita c " +
                    "JOIN paciente p ON c.paciente_id = p.id " +
                    "WHERE CAST(c.paciente_id AS TEXT) ILIKE ? " +
                    "OR CAST(c.doctora_id AS TEXT) ILIKE ? " +
                    "OR CAST(c.fecha AS TEXT) ILIKE ? " +
                    "OR CAST(c.hora_inicio AS TEXT) ILIKE ? " +
                    "OR CAST(c.hora_fin AS TEXT) ILIKE ? " +
                    "OR c.estado ILIKE ? " +
                    "OR c.observaciones ILIKE ? " +
                    "OR p.nombre ILIKE ?";


    //Listar todas las citas
    private static final String SELECT_ALL =
            "SELECT * " +
                    "FROM cita " +
                    "ORDER BY fecha, hora_inicio";


    // CONSULTA SOLAPAMIENTO
    private static final String SOLAPAMIENTO_SQL =
            "SELECT 1 " +
                    "FROM cita " +
                    "WHERE doctora_id=? AND fecha=? AND (? < hora_fin AND ? > hora_inicio)";

    private static final String SOLAPAMIENTO_SQL_UPDATE =
            "SELECT 1 " +
                    "FROM cita " +
                    "WHERE doctora_id=? " +
                    "AND fecha=? " +
                    "AND id <> ? " +
                    "AND (? < hora_fin AND ? > hora_inicio)";


    // REGISTRAR
    public void registrar(Cita c) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {

            ps.setInt(1, c.getIdPaciente());
            ps.setInt(2, c.getIdDoctora());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setTime(4, Time.valueOf(c.getHoraInicio()));
            ps.setTime(5, Time.valueOf(c.getHoraFin()));
            ps.setString(6, c.getEstado().name());
            ps.setString(7, c.getObservaciones());

            ps.executeUpdate();
        }
    }

    // MODIFICAR
    public void modificar(Cita c) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setInt(1, c.getIdPaciente());
            ps.setInt(2, c.getIdDoctora());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setTime(4, Time.valueOf(c.getHoraInicio()));
            ps.setTime(5, Time.valueOf(c.getHoraFin()));
            ps.setString(6, c.getEstado().name());
            ps.setString(7, c.getObservaciones());
            ps.setInt(8, c.getIdCita());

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

    // BUSCAR (por id)
    public Cita buscarPorId(int id) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return new Cita(
                        rs.getInt("id"),
                        rs.getInt("paciente_id"),
                        rs.getInt("doctora_id"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getTime("hora_inicio").toLocalTime(),
                        rs.getTime("hora_fin").toLocalTime(),
                        EstadoCita.valueOf(rs.getString("estado")),
                        rs.getString("observaciones")
                );
            }
        }

        return null;
    }


    //BUSCAR (por coincidencia)
    public List<Cita> buscar(String textoBusqueda) throws SQLException {

        List<Cita> listaResultado = new ArrayList<>();

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SEARCH_SQL)) {

            String criterio = "%" + textoBusqueda + "%";

            ps.setString(1, criterio);
            ps.setString(2, criterio);
            ps.setString(3, criterio);
            ps.setString(4, criterio);
            ps.setString(5, criterio);
            ps.setString(6, criterio);
            ps.setString(7, criterio);
            ps.setString(8, criterio);


            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Cita c = new Cita();

                    c.setIdCita(rs.getInt("id"));
                    c.setIdPaciente(rs.getInt("paciente_id"));
                    c.setIdDoctora(rs.getInt("doctora_id"));
                    c.setFecha(rs.getDate("fecha").toLocalDate());
                    c.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    c.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    c.setEstado(EstadoCita.valueOf(rs.getString("estado")));
                    c.setObservaciones(rs.getString("observaciones"));


                    listaResultado.add(c);
                }
            }
        }

        return listaResultado;
    }


    // LISTAR TODOS
    public List<Cita> listarAll() throws SQLException {

        List<Cita> lista = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cita c = new Cita(
                        rs.getInt("id"),
                        rs.getInt("paciente_id"),
                        rs.getInt("doctora_id"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getTime("hora_inicio").toLocalTime(),
                        rs.getTime("hora_fin").toLocalTime(),
                        EstadoCita.valueOf(rs.getString("estado")),
                        rs.getString("observaciones")
                );

                lista.add(c);
            }
        }

        return lista;
    }

    // SOLAPAMIENTO
    public boolean existeSolapamiento(int doctoraId, LocalDate fecha, LocalTime inicio, LocalTime fin) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SOLAPAMIENTO_SQL)) {

            ps.setInt(1, doctoraId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(inicio));
            ps.setTime(4, Time.valueOf(fin));

            ResultSet rs = ps.executeQuery();

            return rs.next();
        }
    }

    public boolean existeSolapamientoEdicion(int citaId, int doctoraId, LocalDate fecha, LocalTime inicio, LocalTime fin)throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SOLAPAMIENTO_SQL_UPDATE)) {

            ps.setInt(1, doctoraId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setInt(3, citaId);
            ps.setTime(4, Time.valueOf(inicio));
            ps.setTime(5, Time.valueOf(fin));

            ResultSet rs = ps.executeQuery();

            return rs.next();
        }
    }
}