package controller;

import modelo.*;
import service.UsuarioService;
import service.SesionService;
import java.time.LocalDate;
import java.util.List;

// El controller llama a service y a la vista
public class UsuarioController {

    private UsuarioService usuarioService;

    public UsuarioController() {
        usuarioService = new UsuarioService();
    }


    // REGISTRAR USUARIO
    public void registrarUsuario(String nombre, String dni, LocalDate fechaNacimiento, int edad, String sexo, String direccion, String telefono, String email, String especialidad, String rol, boolean activo) throws Exception {

                Usuario u = new Usuario(nombre, dni, fechaNacimiento, edad, Sexo.valueOf(sexo), direccion, telefono, email, Especialidad.valueOf(especialidad), Rol.valueOf(rol), activo);

        usuarioService.registrarUsuario(u);
    }


    // MODIFICAR USUARIO
    public void modificarUsuario(String codigoUsuario, String nombre, String dni, LocalDate fechaNacimiento, int edad, String sexo, String direccion, String telefono, String email, String especialidad, String rol, String username, String passwordHash, boolean activo, String dniOriginal) throws Exception {

        Usuario u = new Usuario(codigoUsuario, nombre, dni, fechaNacimiento, edad, Sexo.valueOf(sexo), direccion, telefono, email, Especialidad.valueOf(especialidad), Rol.valueOf(rol), username, passwordHash, activo);

        usuarioService.modificarUsuario(u, dniOriginal);
    }


    // ELIMINAR USUARIO
    public void eliminarUsuario(String dni) throws Exception {
        usuarioService.eliminarUsuario(dni);
    }


    // BUSCAR POR DNI
    public Usuario buscarUsuario(String dni) throws Exception {
        return usuarioService.buscarUsuario(dni);
    }

    // BUSCAR POR ID
    public Usuario buscarUsuarioPorId(int id) throws Exception {
        return usuarioService.buscarUsuarioPorId(id);
    }


    // BUSCAR POR COINCIDENCIA
    public List<Usuario> buscarCoincidencia(String texto) throws Exception {
        return usuarioService.buscarCoincidencia(texto);
    }


    // LISTAR TODOS
    public List<Usuario> listarTodos() throws Exception {
        return usuarioService.listarTodosUsuarios();
    }


    // CAMBIAR ACCESO DEL USUARIO LOGUEADO
    public void cambiarAcceso(String username, String password) throws Exception {

        Usuario actual = SesionService.getUsuario();

        if (actual == null) {
            throw new Exception("No se ha iniciado sesión");
        }

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new Exception("Los datos de acceso no pueden estar vacíos");
        }

        Usuario u = new Usuario(
                actual.getCodigoUsuario(),
                actual.getNombre(),
                actual.getDni(),
                actual.getFechaNacimiento(),
                actual.getEdad(),
                actual.getSexo(),
                actual.getDireccion(),
                actual.getTelefono(),
                actual.getEmail(),
                actual.getEspecialidad(),
                actual.getRol(),
                username,
                password,
                //actual.getPasswordHash(),
                actual.getActivo()
        );


        usuarioService.cambiarDatosAcceso(u);
    }
}