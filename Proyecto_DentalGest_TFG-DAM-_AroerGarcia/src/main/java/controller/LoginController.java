package controller;

import modelo.Usuario;
import service.AutentificacionService;

public class LoginController {

    private AutentificacionService authService;

    public LoginController() {
        authService = new AutentificacionService();
    }

    public Usuario login(String username, String password) {

        try {
            return authService.login(username, password);
        } catch (Exception e) {
            return null;
        }

    }
}