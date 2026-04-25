package service;


import dao.UsuarioDAO;
import javafx.scene.control.Alert;
import modelo.Usuario;

import java.sql.SQLException;
import java.util.List;

// El service llama a dao
public class UsuarioService {

    private UsuarioDAO usuarioDAO;


    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
    }


    // REGISTRAR
    public void registrarUsuario(Usuario u) throws Exception {

        if (u.getNombre() == null || u.getNombre().isBlank()) {
            mostrarAlerta("Fallo", "El nombre del usuario es obligatorio");
            throw new Exception("El nombre del usuario es obligatorio");
        }

        if (u.getDni() == null || u.getDni().isBlank()) {
            mostrarAlerta("Fallo", "El DNI es obligatorio");
            throw new Exception("El DNI es obligatorio");
        }


        if (u.getRol() == null) {
            mostrarAlerta("Fallo", "El rol del usuario es obligatorio");
            throw new Exception("El rol es obligatorio");
        }

        // Comprobar duplicado
        Usuario existente = usuarioDAO.buscarPorDNI(u.getDni());

        if (existente != null) {
            mostrarAlerta("Usuario duplicado", "Ya existe un usuario con ese DNI");
            throw new Exception("Ya existe un usuario con ese DNI");
        }


        usuarioDAO.registrar(u);
    }


    // MODIFICAR
    public void modificarUsuario(Usuario u, String dniOriginal) throws Exception {

        if (u.getDni() == null || u.getDni().isBlank()) {
            mostrarAlerta("Faltan datos", "El DNI del usuario es obligatorio");
            throw new Exception("El DNI es obligatorio");
        }

        usuarioDAO.modificar(u, dniOriginal);
    }


    // ELIMINAR
    public void eliminarUsuario(String dni) throws SQLException {
        usuarioDAO.eliminar(dni);
    }


    // BUSCAR POR DNI
    public Usuario buscarUsuario(String dni) throws SQLException {
        return usuarioDAO.buscarPorDNI(dni);
    }

    // BUSCAR POR ID
    public Usuario buscarUsuarioPorId(int id) throws SQLException {
        return usuarioDAO.buscarPorId(id);
    }


    // BUSCAR POR COINCIDENCIA
    public List<Usuario> buscarCoincidencia(String texto) throws SQLException {
        return usuarioDAO.buscar(texto);
    }


    // LISTAR TODOS LOS USUARIOS
    public List<Usuario> listarTodosUsuarios() throws SQLException {
        return usuarioDAO.listarAll();
    }


    // CAMBIAR DATOS DE ACCESO
    public void cambiarDatosAcceso(Usuario u) throws Exception {

        u.cambiarPassword(u.getPasswordHash());
        //u.cambiarPassword(nuevaPassword);

        //usuarioDAO.modificar(u);
        usuarioDAO.actualizarAcceso(u);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}