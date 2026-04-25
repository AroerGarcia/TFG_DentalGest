package dao;

import bbdd.ConexionBD;
import modelo.Especialidad;
import modelo.Rol;
import modelo.Sexo;
import modelo.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// El DAO llama a la BD
public class UsuarioDAO {


    // CONSULTAS SQL
    // Insertar usuario
    private static final String INSERT_SQL =
            "INSERT INTO usuario (codigo_usuario, nombre, dni, fecha_nacimiento, edad, sexo, direccion, telefono, email, especialidad, rol, username, password_hash, activo) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    // Modificar usuario
    private static final String UPDATE_SQL =
            "UPDATE usuario SET codigo_usuario=?, nombre=?, dni=?, fecha_nacimiento=?, edad=?, sexo=?, direccion=?, telefono=?, email=?, especialidad=?, rol=?, username=?, password_hash=?, activo=? WHERE dni=?";

    // Eliminar usuario
    private static final String DELETE_SQL =
            "DELETE FROM usuario WHERE dni=?";

    //Eliminar usuario por username
    private static final String DELETE_BY_USERNAME_SQL =
            "DELETE FROM usuario WHERE username=?";


    //Buscar por dni
    private static final String SELECT_BY_DNI_SQL =
            "SELECT id, codigo_usuario, nombre, dni, fecha_nacimiento, edad, sexo, direccion, telefono, email, especialidad, rol, username, password_hash, activo " +
                    "FROM usuario " +
                    "WHERE dni=?";

    //Buscar por id
    private static final String SELECT_BY_ID_SQL =
            "SELECT id, codigo_usuario, nombre, dni, fecha_nacimiento, edad, sexo, direccion, telefono, email, especialidad, rol, username, password_hash, activo " +
                    "FROM usuario " +
                    "WHERE id=?";

    // Buscar por coincidencia (codigo_paciente, nombre, dni, direccion,  telefono, email, rol, username)
    private static final String SEARCH_SQL =
            "SELECT id, codigo_usuario, nombre, dni, fecha_nacimiento, edad, sexo, direccion, telefono, email, especialidad, rol, username, password_hash, activo " +
                    "FROM usuario " +
                    "WHERE codigo_usuario ILIKE ? OR nombre ILIKE ? OR dni ILIKE ? OR fecha_nacimiento ILIKE ? OR edad ILIKE ? OR sexo ILIKE ? OR direccion ILIKE ? OR telefono ILIKE ? OR email ILIKE ? OR especialidad ILIKE ? OR rol ILIKE ?";

    // Listar todos
    private static final String SELECT_ALL =
            "SELECT * FROM usuario ORDER BY nombre";

    // Actualizar acceso (username + password)
    private static final String UPDATE_ACCESO =
            "UPDATE usuario SET username=?, password_hash=? WHERE dni=?";



    // REGISTRAR
    public void registrar(Usuario u) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {


            ps.setString(1, u.getCodigoUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getDni());
            ps.setDate(4, Date.valueOf(u.getFechaNacimiento()));
            ps.setInt(5, u.getEdad());
            ps.setString(6, u.getSexo().name());
            ps.setString(7, u.getDireccion());
            ps.setString(8, u.getTelefono());
            ps.setString(9, u.getEmail());
            ps.setString(10, u.getEspecialidad().name());
            ps.setString(11, u.getRol().name());
            ps.setString(12, u.getUsername());
            ps.setString(13, u.getPasswordHash());
            ps.setBoolean(14, u.getActivo());

            ps.executeUpdate();
        }
    }


    // MODIFICAR
    public void modificar(Usuario u, String dniOriginal) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, u.getCodigoUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getDni());
            ps.setDate(4, Date.valueOf(u.getFechaNacimiento()));
            ps.setInt(5, u.getEdad());
            ps.setString(6, u.getSexo().name());
            ps.setString(7, u.getDireccion());
            ps.setString(8, u.getTelefono());
            ps.setString(9, u.getEmail());
            ps.setString(10, u.getEspecialidad().name());
            ps.setString(11, u.getRol().name());
            ps.setString(12, u.getUsername());
            ps.setString(13, u.getPasswordHash());
            ps.setBoolean(14, u.getActivo());

            ps.setString(15, dniOriginal);

            ps.executeUpdate();
        }
    }


    // ELIMINAR
    public void eliminar(String dni) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setString(1, dni);
            ps.executeUpdate();
        }
    }

    //ELIMINAR2 (por username)
    public void eliminarByUsername(String username) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_BY_USERNAME_SQL)) {

            ps.setString(1, username);
            ps.executeUpdate();
        }
    }



    // BUSCAR (por dni)
    public Usuario buscarPorDNI(String dni) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_DNI_SQL)) {

            ps.setString(1, dni); // Asignamos el dni al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUsuario(rs);
                }
            }
        }

        return null;
    }


    // Buscar usuario (por id)
    public Usuario buscarPorId(int id) throws SQLException {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id); // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUsuario(rs);
                }
            }
        }

        return null;
    }


    // BUSCAR (por coincidencia)
    public List<Usuario> buscar(String texto) throws SQLException {

        List<Usuario> listaUsuario = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_SQL)) {

            String criterio = "%" + texto + "%";

            ps.setString(1, criterio);
            ps.setString(2, criterio);
            ps.setString(3, criterio);
            ps.setString(4, criterio);
            ps.setString(5, criterio);
            ps.setString(6, criterio);
            ps.setString(7, criterio);
            ps.setString(8, criterio);
            ps.setString(9, criterio);
            ps.setString(10, criterio);
            ps.setString(11, criterio);


            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    //listaUsuario.add(mapUsuario(rs));
                    Usuario u = new Usuario();

                    u.setId(rs.getInt("id"));
                    u.setCodigoUsuario(rs.getString("codigo_usuario"));
                    u.setNombre(rs.getString("nombre"));
                    u.setDni(rs.getString("dni"));
                    u.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
                    u.setEdad(rs.getInt("edad"));
                    u.setSexo(Sexo.valueOf(rs.getString("sexo")));
                    u.setDireccion(rs.getString("direccion"));
                    u.setTelefono(rs.getString("telefono"));
                    u.setEmail(rs.getString("email"));
                    u.setEspecialidad(Especialidad.valueOf(rs.getString("especialidad")));
                    u.setRol(Rol.valueOf(rs.getString("rol")));
                    u.setUsername(rs.getString("username"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setActivo(rs.getBoolean("activo"));

                    listaUsuario.add(u);
                }
            }
        }

        return listaUsuario;
    }


    // LISTAR TODOS
    public List<Usuario> listarAll() throws SQLException {

        List<Usuario> listaResultado = new ArrayList<>();

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                listaResultado.add(mapUsuario(rs));
            }
        }

        return listaResultado;
    }


    // ACTUALIZAR ACCESO
    public void actualizarAcceso(Usuario u) throws Exception {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_ACCESO)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getDni());

            ps.executeUpdate();
        }catch (SQLException e){
            throw new Exception("El usuario " + u.getUsername() + " ya existe. Elija otro nombre");
        }
    }


    // MAPEO (datos generales)
    private Usuario mapUsuario(ResultSet rs) throws SQLException {

        Usuario u = new Usuario(

                rs.getString("codigo_usuario"),
                rs.getString("nombre"),
                rs.getString("dni"),
                rs.getDate("fecha_nacimiento").toLocalDate(),
                rs.getInt("edad"),
                Sexo.valueOf(rs.getString("sexo")),
                rs.getString("direccion"),
                rs.getString("telefono"),
                rs.getString("email"),
                Especialidad.valueOf(rs.getString("especialidad")),
                Rol.valueOf(rs.getString("rol")),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getBoolean("activo")
        );

        u.setId(rs.getInt("id"));

        return u;

    }


}