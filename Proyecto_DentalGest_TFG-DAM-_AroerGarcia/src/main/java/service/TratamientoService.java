package service;

import dao.TratamientoDAO;
import javafx.scene.control.Alert;
import modelo.Tratamiento;

import java.sql.SQLException;
import java.util.List;

// El service llama a dao
public class TratamientoService {

    private TratamientoDAO tratamientoDAO;

    public TratamientoService() {
        this.tratamientoDAO = new TratamientoDAO();
    }

    // REGISTRAR
    public void registrarTratamiento(Tratamiento t) throws Exception {

        if (t.getNombre() == null || t.getNombre().isBlank()) {
            mostrarAlerta("Fallo", "El nombre del tratamiento es obligatorio");
            throw new Exception("El nombre del tratamiento es obligatorio");
        }

        // Comprobar duplicado
        Tratamiento existente = tratamientoDAO.buscarPorNombre(t.getNombre());

        if (existente != null) {
            mostrarAlerta("Duplicado", "Ya existe un tratamiento con ese nombre");
            throw new Exception("Ya existe un tratamiento con ese nombre");
        }

        tratamientoDAO.registrar(t);
    }

    // MODIFICAR
    public void modificarTratamiento(Tratamiento t, String nombreOriginal) throws Exception {

        if (t.getNombre() == null || t.getNombre().isBlank()) {
            mostrarAlerta("Faltan datos", "El nombre del tratamiento es obligatorio");
            throw new Exception("El nombre es obligatorio");
        }

        if (t.getPrecio() < 0) {
            mostrarAlerta("Error en el precio", "El precio del tratamiento debe ser un número positivo");
            throw new Exception("El precio no es válido");
        }


        tratamientoDAO.modificar(t, nombreOriginal);
    }

    // ELIMINAR
    public void eliminarTratamiento(String nombre) throws SQLException {
        tratamientoDAO.eliminar(nombre);
    }

    // BUSCAR POR NOMBRE
    public Tratamiento buscarTratamiento(String nombre) throws SQLException {
        return tratamientoDAO.buscarPorNombre(nombre);
    }

    // BUSCAR POR COINCIDENCIA
    public List<Tratamiento> buscarCoincidencia(String texto) throws SQLException {
        return tratamientoDAO.buscar(texto);
    }

    // LISTAR TODOS
    public List<Tratamiento> listarTodosTratamientos() throws SQLException {
        return tratamientoDAO.listarAll();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}