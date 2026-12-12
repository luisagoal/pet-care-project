package co.petcare.modelo;

import java.time.LocalDate;

public class Administrador extends Usuario {
    private static final long serialVersionUID = 1L;

    public Administrador(String nombre, String correo, String contrasena, String ciudad, LocalDate creado) {
        super(nombre, correo, contrasena, ciudad, creado);
    }

    @Override public Rol getRol() { return Rol.ADMINISTRADOR; }
    @Override public String getVistaInicio() { return "panel-admin"; }
}
