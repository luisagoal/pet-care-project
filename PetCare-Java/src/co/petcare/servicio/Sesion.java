package co.petcare.servicio;

import co.petcare.modelo.Usuario;

/** Resultado de iniciar sesión: el usuario y su token de acceso. */
public class Sesion {
    private final Usuario usuario;
    private final String token;

    public Sesion(Usuario usuario, String token) {
        this.usuario = usuario;
        this.token = token;
    }

    public Usuario getUsuario() { return usuario; }

    /** Valor de la cabecera Authorization: "Bearer pc.{id}". */
    public String getCabecera() { return "Bearer " + token; }
}
