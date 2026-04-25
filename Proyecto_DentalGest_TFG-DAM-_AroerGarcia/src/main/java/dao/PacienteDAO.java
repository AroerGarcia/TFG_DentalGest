package dao;

import bbdd.ConexionBD;
import modelo.Paciente;
import modelo.Sexo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//El dao llama a bbdd
public class PacienteDAO {

    //CONSULTAS SQL (Molde de las consultas)
    //Insertar paciente
    private static final String INSERT_SQL =
            "INSERT INTO paciente (codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email) VALUES (?,?,?,?,?,?,?,?,?)";

    //Modificar paciente
    private static final String UPDATE_SQL =
            "UPDATE paciente SET codigo_paciente=?, nombre=?, dni=?, fecha_nacimiento=?, edad=?, sexo=?, alergias=?, telefono=?, email=? WHERE dni=?";

    //Eliminar paciente
    private static final String DELETE_SQL =
            "DELETE FROM paciente WHERE dni=?";

    //Buscar pacientes por dni
    private static final String SELECT_BY_DNI_SQL =
            //"SELECT codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email " +
            "SELECT id, codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email " +
                    "FROM paciente " +
                    "WHERE dni=?";

    //Buscar pacientes por id
    private static final String SELECT_BY_ID_SQL =
            "SELECT id, codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email " +
                    "FROM paciente " +
                    "WHERE id=?";

    //Buscar pacientes por coincidencia (codigo_paciente, nombre, dni, telefono o email)
    private static final String SEARCH_SQL =
            "SELECT codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email " +
                    "FROM paciente " +
                    "WHERE codigo_paciente ILIKE ? OR nombre ILIKE ? OR dni ILIKE ? OR fecha_nacimiento ILIKE ? OR edad ILIKE ? OR sexo ILIKE ? OR alergias ILIKE ? OR telefono ILIKE ? OR email ILIKE ?";

    //Listar todos los pacientes
    private static final String SELECT_ALL_SQL =
            "SELECT id, codigo_paciente, nombre, dni, fecha_nacimiento, edad, sexo, alergias, telefono, email FROM paciente ORDER BY nombre";


    //REGISTRAR
    public void registrar(Paciente p) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(INSERT_SQL)) {

            ps.setString(1, p.getCodigoPaciente());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDni());
            ps.setDate(4, Date.valueOf(p.getFechaNacimiento()));
            ps.setInt(5, p.getEdad());
            ps.setString(6, p.getSexo().name());
            ps.setString(7, p.getAlergias());
            ps.setString(8, p.getTelefono());
            ps.setString(9, p.getEmail());

            ps.executeUpdate();
        }
    }

    //MODIFICAR
    public void modificar(Paciente p, String dniOriginal) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, p.getCodigoPaciente());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDni());
            ps.setDate(4, Date.valueOf(p.getFechaNacimiento()));
            ps.setInt(5, p.getEdad());
            ps.setString(6, p.getSexo().name());
            ps.setString(7, p.getAlergias());
            ps.setString(8, p.getTelefono());
            ps.setString(9, p.getEmail());

            ps.setString(10, dniOriginal);

            ps.executeUpdate();
        }
    }


    //ELIMINAR
    public void eliminar(String dni) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(DELETE_SQL)) {

            ps.setString(1, dni);

            ps.executeUpdate();
        }
    }


    //BUSCAR (por dni)
    public Paciente buscarPorDNI(String dni) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SELECT_BY_DNI_SQL)) {

            ps.setString(1, dni); // Asignamos el dni al parámetro ?


            try (ResultSet rs = ps.executeQuery()) {
                // executeQuery() devuelve un ResultSet, una tabla virtual con las filas devueltas.

                if (rs.next()) {
                    Sexo sexo = Sexo.valueOf(rs.getString("sexo"));

                    return new Paciente(
                        rs.getInt("id"),    // Columna 'id'
                        rs.getString("codigo_paciente"),    // Columna 'codido_paciente'
                        rs.getString("nombre"),             // Columna 'nombre'
                        rs.getString("dni"),                // Columna 'dni'
                        rs.getDate("fecha_nacimiento").toLocalDate(),                // Columna 'fecha_nacimiento'
                        rs.getInt("edad"),                // Columna 'edad'
                        sexo,                // Columna 'sexo'
                        rs.getString("alergias"),           // Columna 'alergias'
                        rs.getString("telefono"),           // Columna 'telefono'
                        rs.getString("email")              // Columna 'email'
                    );

                }
            }
        }

        return null;
    }


    //BUSCAR (por coincidencia)
    public List<Paciente> buscar(String textoBusqueda) throws SQLException {

        List<Paciente> listaResultado = new ArrayList<>();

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
            ps.setString(9, criterio);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Paciente p = new Paciente();

                    p.setCodigoPaciente(rs.getString("codigo_paciente"));
                    p.setNombre(rs.getString("nombre"));
                    p.setDni(rs.getString("dni"));
                    p.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
                    p.setEdad(rs.getInt("edad"));
                    p.setSexo(Sexo.valueOf(rs.getString("sexo")));
                    p.setAlergias(rs.getString("alergias"));
                    p.setTelefono(rs.getString("telefono"));
                    p.setEmail(rs.getString("email"));

                    listaResultado.add(p);
                }
            }
        }

        return listaResultado;
    }


    //LISTAR TODOS
    public List<Paciente> listarAll() throws SQLException {

        List<Paciente> listaResultado = new ArrayList<>();

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Paciente p = new Paciente();

                p.setIdPaciente(rs.getInt("id"));
                p.setCodigoPaciente(rs.getString("codigo_paciente"));
                p.setNombre(rs.getString("nombre"));
                p.setDni(rs.getString("dni"));
                p.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
                p.setEdad(rs.getInt("edad"));
                p.setSexo(Sexo.valueOf(rs.getString("sexo")));
                p.setAlergias(rs.getString("alergias"));
                p.setTelefono(rs.getString("telefono"));
                p.setEmail(rs.getString("email"));

                listaResultado.add(p);
            }

            return listaResultado;
        }
    }

    //Buscar paciente (por id)
    public Paciente buscarPorId(int id) throws SQLException {

        //String sql = "SELECT * FROM paciente WHERE id=?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id); // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {
                // executeQuery() devuelve un ResultSet, una tabla virtual con las filas devueltas.

                if (rs.next()) {
                    Sexo sexo = Sexo.valueOf(rs.getString("sexo"));

                    return new Paciente(

                            rs.getInt("id"),    // Columna 'id'
                            rs.getString("codigo_paciente"),    // Columna 'codido_paciente'
                            rs.getString("nombre"),             // Columna 'nombre'
                            rs.getString("dni"),                // Columna 'dni'
                            rs.getDate("fecha_nacimiento").toLocalDate(),                // Columna 'fecha_nacimiento'
                            rs.getInt("edad"),                // Columna 'edad'
                            sexo,                // Columna 'sexo'
                            rs.getString("alergias"),           // Columna 'alergias'
                            rs.getString("telefono"),           // Columna 'telefono'
                            rs.getString("email")              // Columna 'email'
                    );

                }
            }
        }

        return null;
    }


}
