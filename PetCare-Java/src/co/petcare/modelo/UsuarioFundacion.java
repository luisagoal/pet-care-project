package co.petcare.modelo;

import java.time.LocalDate;

/** Cuenta de una fundación: solo gestiona las mascotas de su fundación. */
public class UsuarioFundacion extends Usuario {
    private static final long serialVersionUID = 1L;
    private final int fundacionId;

    public UsuarioFundacion(String nombre, String correo, String contrasena, String ciudad,
                            LocalDate creado, int fundacionId) {
        super(nombre, correo, contrasena, ciudad, creado);
        this.fundacionId = fundacionId;
    }

    public int getFundacionId() { return fundacionId; }

    @Override public Rol getRol() { return Rol.FUNDACION; }
    @Override public String getVistaInicio() { return "panel-fundacion"; }
}
