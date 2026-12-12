package co.petcare.servicio;

import co.petcare.excepciones.ErrorApi;
import co.petcare.modelo.Adoptante;
import co.petcare.modelo.Rol;
import co.petcare.modelo.Usuario;
import co.petcare.repositorio.BaseDatos;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Registro, inicio de sesión y validación de token y rol (RF-03, RF-04, RNF-01). */
public class ServicioAutenticacion {
    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    private final BaseDatos db;

    public ServicioAutenticacion(BaseDatos db) { this.db = db; }

    /** POST /api/login */
    public Sesion iniciarSesion(String correo, String contrasena) {
        String c = correo == null ? "" : correo.trim().toLowerCase();
        Usuario u = db.usuarios().filtrar(x -> x.getCorreo().equalsIgnoreCase(c)).stream().findFirst().orElse(null);
        if (u == null || !u.verificarContrasena(contrasena == null ? "" : contrasena))
            throw ErrorApi.noAutorizado("Correo o contraseña incorrectos.");
        if (!u.isActivo())
            throw ErrorApi.prohibido("Tu cuenta está desactivada. Contacta al administrador.");
        return new Sesion(u, "pc." + u.getId());
    }

    /** Valida los datos del formulario de registro; devuelve errores por campo. */
    public static Map<String, String> validarRegistro(String nombre, String correo, String ciudad,
                                                      String contrasena, String confirmar) {
        Map<String, String> e = new LinkedHashMap<>();
        if (nombre == null || nombre.trim().length() < 3) e.put("nombre", "Escribe tu nombre completo.");
        if (correo == null || !CORREO.matcher(correo.trim()).matches()) e.put("correo", "Escribe un correo válido (ej: nombre@correo.co).");
        if (ciudad == null || ciudad.isBlank()) e.put("ciudad", "Indica tu ciudad o municipio.");
        if (contrasena == null || contrasena.length() < 8 || !contrasena.matches(".*\\d.*"))
            e.put("contrasena", "Usa al menos 8 caracteres e incluye un número.");
        if (contrasena != null && !contrasena.equals(confirmar)) e.put("confirmar", "Las contraseñas no coinciden.");
        return e;
    }

    /** POST /api/usuarios: crea siempre una cuenta de rol Adoptante. */
    public Sesion registrar(String nombre, String correo, String ciudad, String contrasena, String confirmar) {
        Map<String, String> errores = validarRegistro(nombre, correo, ciudad, contrasena, confirmar);
        if (!errores.isEmpty()) throw new ErrorApi(400, String.join(" ", errores.values()));
        boolean existe = !db.usuarios().filtrar(x -> x.getCorreo().equalsIgnoreCase(correo.trim())).isEmpty();
        if (existe) throw ErrorApi.conflicto("Ya existe una cuenta con ese correo.");
        Usuario u = db.usuarios().guardar(new Adoptante(nombre.trim(), correo.trim(), contrasena, ciudad.trim(), LocalDate.now()));
        db.guardar();
        return new Sesion(u, "pc." + u.getId());
    }

    /** Equivale a exigirToken(): resuelve la cabecera Authorization. */
    public Usuario exigirToken(String cabecera) {
        if (cabecera == null || cabecera.isBlank()) throw ErrorApi.noAutorizado("Token ausente: inicia sesión.");
        return db.usuarios().listar().stream()
                .filter(u -> ("Bearer pc." + u.getId()).equals(cabecera) && u.isActivo())
                .findFirst()
                .orElseThrow(() -> ErrorApi.noAutorizado("Token inválido o usuario inactivo."));
    }

    /** Equivale a exigirRol(): lanza 403 si el rol no está permitido. */
    public static void exigirRol(Usuario u, Rol... roles) {
        if (!u.tieneRol(roles)) throw ErrorApi.prohibido("Tu rol no tiene permiso para esta acción.");
    }
}
