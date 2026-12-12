package co.petcare.modelo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;

/**
 * Usuario del sistema. Es abstracta: cada rol es una subclase que
 * define sus propios permisos (polimorfismo).
 */
public abstract class Usuario extends Entidad {
    private static final long serialVersionUID = 1L;
    private String nombre;
    private String correo;
    private String hashContrasena;
    private String ciudad;
    private boolean activo = true;
    private final LocalDate creado;

    protected Usuario(String nombre, String correo, String contrasena, String ciudad, LocalDate creado) {
        this.nombre = nombre;
        this.correo = correo;
        this.hashContrasena = resumen(contrasena);
        this.ciudad = ciudad;
        this.creado = creado;
    }

    /** Cada subclase indica su rol. */
    public abstract Rol getRol();

    /** Vista a la que se envía al usuario después de iniciar sesión. */
    public abstract String getVistaInicio();

    public boolean tieneRol(Rol... roles) {
        for (Rol r : roles) if (r == getRol()) return true;
        return false;
    }

    /** La contraseña nunca se guarda en claro: se compara su resumen SHA-256. */
    public boolean verificarContrasena(String contrasena) {
        return hashContrasena.equals(resumen(contrasena));
    }

    private static String resumen(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getCiudad() { return ciudad; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public LocalDate getCreado() { return creado; }

    @Override
    public String toString() {
        return String.format("#%d %-24s %-26s %-13s %s", getId(), nombre, correo, getRol(), activo ? "Activo" : "Inactivo");
    }
}
