package service;

import bbdd.ConexionBD;
import modelo.Especialidad;
import modelo.Rol;
import modelo.Sexo;
import modelo.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AutentificacionService {

    private static final String SQL =
            "SELECT * FROM usuario WHERE LOWER(username) = LOWER(?) AND activo = true";

    public Usuario login(String username, String password) throws Exception {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String hash = rs.getString("password_hash");

                if (BCrypt.checkpw(password, hash)) {

                    Usuario usuario = new Usuario(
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

                    usuario.setId(rs.getInt("id"));

                    return usuario;

                }
            }
        }
        return null;
    }
}