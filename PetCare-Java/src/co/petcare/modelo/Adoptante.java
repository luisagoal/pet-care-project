package co.petcare.modelo;

import java.time.LocalDate;

public class Adoptante extends Usuario {
    private static final long serialVersionUID = 1L;

    public Adoptante(String nombre, String correo, String contrasena, String ciudad, LocalDate creado) {
        super(nombre, correo, contrasena, ciudad, creado);
    }

    @Override public Rol getRol() { return Rol.ADOPTANTE; }
    @Override public String getVistaInicio() { return "catalogo"; }
}
