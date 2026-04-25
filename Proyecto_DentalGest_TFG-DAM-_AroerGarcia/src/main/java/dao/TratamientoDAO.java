package dao;

import bbdd.ConexionBD;
import modelo.Tratamiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TratamientoDAO {

    //CONSULTAS SQL (Molde de las consultas)
    //Insertar Tratamiento
    private static final String INSERT_SQL =
            "INSERT INTO tratamiento (nombre, descripcion, precio) VALUES (?,?,?)";

    //Modificar Tratamiento
    private static final String UPDATE_SQL =
            "UPDATE tratamiento SET nombre=?, descripcion=?, precio=? WHERE nombre=?";

    //Eliminar Tratamiento
    private static final String DELETE_SQL =
            "DELETE FROM tratamiento WHERE nombre=?";

    //Buscar Tratamiento por nombre
    private static final String SELECT_BY_NAME_SQL =
            "SELECT nombre, descripcion, precio " +
                    "FROM tratamiento " +
                    "WHERE nombre=?";

    //Buscar Tratamiento por coincidencia (nombre, descripcion, precio)
    private static final String SEARCH_SQL =
            "SELECT nombre, descripcion, precio " +
                    "FROM tratamiento " +
                    "WHERE nombre ILIKE ? OR descripcion ILIKE ? OR precio ILIKE ?";

    //Listar todos los Tratamiento
    private static final String SELECT_ALL_SQL =
            "SELECT id, nombre, descripcion, precio FROM tratamiento ORDER BY nombre";


    //REGISTRAR
    public void registrar(Tratamiento t) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(INSERT_SQL)) {

            ps.setString(1, t.getNombre());
            ps.setString(2, t.getDescripcion());
            ps.setDouble(3, t.getPrecio());

            ps.executeUpdate();
        }
    }

    //MODIFICAR
    public void modificar(Tratamiento t, String nombreOriginal) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, t.getNombre());
            ps.setString(2, t.getDescripcion());
            ps.setDouble(3, t.getPrecio());

            ps.setString(4, nombreOriginal);

            ps.executeUpdate();

        }
    }


    //ELIMINAR
    public void eliminar(String nombre) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(DELETE_SQL)) {

            ps.setString(1, nombre);

            ps.executeUpdate();
        }
    }


    //BUSCAR (por nombre)
    public Tratamiento buscarPorNombre(String nombre) throws SQLException {

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SELECT_BY_NAME_SQL)) {

            ps.setString(1, nombre); // Asignamos el nombre al parámetro ?


            try (ResultSet rs = ps.executeQuery()) {


                if (rs.next()) {

                    return new Tratamiento(
                            rs.getString("nombre"),    // Columna 'nombre'
                            rs.getString("descripcion"),             // Columna 'descripcion'
                            rs.getDouble("precio")              // Columna 'precio'
                    );

                }
            }
        }

        return null;
    }


    //BUSCAR (por coincidencia)
    public List<Tratamiento> buscar(String textoBusqueda) throws SQLException {

        List<Tratamiento> listaTratamiento= new ArrayList<>();

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SEARCH_SQL)) {

            String criterio = "%" + textoBusqueda + "%";

            ps.setString(1, criterio);
            ps.setString(2, criterio);
            ps.setString(3, criterio);


            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Tratamiento t = new Tratamiento();

                    t.setNombre(rs.getString("nombre"));
                    t.setDescripcion(rs.getString("descripcion"));
                    t.setPrecio(rs.getDouble("precio"));

                    listaTratamiento.add(t);
                }
            }
        }

        return listaTratamiento;
    }


    //LISTAR TODOS
    public List<Tratamiento> listarAll() throws SQLException {

        List<Tratamiento> listaResultado = new ArrayList<>();

        try (Connection miConexion = ConexionBD.getConnection();
             PreparedStatement ps = miConexion.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Tratamiento t = new Tratamiento();
                t.setId(rs.getInt("id"));
                t.setNombre(rs.getString("nombre"));
                t.setDescripcion(rs.getString("descripcion"));
                t.setPrecio(rs.getDouble("precio"));


                listaResultado.add(t);
            }

            return listaResultado;
        }
    }
}
