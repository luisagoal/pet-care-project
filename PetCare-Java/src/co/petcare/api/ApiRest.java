package co.petcare.api;

import co.petcare.excepciones.ErrorApi;
import co.petcare.repositorio.BaseDatos;
import co.petcare.servicio.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fachada que expone los servicios con la forma de la API REST de Express:
 * cada llamada se traduce a un código HTTP y queda en el registro (bitácora).
 */
public class ApiRest {
    private static final Map<Integer, String> NOMBRES = Map.of(200, "OK", 201, "Creado", 400, "Solicitud inválida",
            401, "No autorizado", 403, "Prohibido", 404, "No encontrado", 409, "Conflicto", 500, "Error interno");
    private static final int MAX_REGISTROS = 40;

    private final ServicioAutenticacion auth;
    private final ServicioMascotas mascotas;
    private final ServicioSolicitudes solicitudes;
    private final ServicioUsuarios usuarios;
    private final LinkedList<RegistroHttp> bitacora = new LinkedList<>();

    public ApiRest(BaseDatos db) {
        this.auth = new ServicioAutenticacion(db);
        this.mascotas = new ServicioMascotas(db);
        this.solicitudes = new ServicioSolicitudes(db);
        this.usuarios = new ServicioUsuarios(db);
    }

    public ServicioAutenticacion auth() { return auth; }
    public ServicioMascotas mascotas() { return mascotas; }
    public ServicioSolicitudes solicitudes() { return solicitudes; }
    public ServicioUsuarios usuarios() { return usuarios; }

    public static String nombreHttp(int codigo) { return NOMBRES.getOrDefault(codigo, ""); }

    /**
     * Ejecuta una operación, convierte las excepciones en códigos HTTP y la
     * registra en la bitácora con su tiempo de respuesta.
     */
    public <T> Respuesta<T> llamar(String metodo, String url, int codigoExito, Supplier<T> operacion) {
        long t0 = System.nanoTime();
        Respuesta<T> r;
        try {
            r = Respuesta.ok(codigoExito, operacion.get());
        } catch (ErrorApi e) {
            r = Respuesta.error(e.getCodigo(), e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            r = Respuesta.error(400, e.getMessage());
        }
        bitacora.addFirst(new RegistroHttp(metodo, url, r.getCodigo(), (System.nanoTime() - t0) / 1_000_000));
        if (bitacora.size() > MAX_REGISTROS) bitacora.removeLast();
        return r;
    }

    public List<RegistroHttp> getBitacora() { return new ArrayList<>(bitacora); }

    /** Enrutador de las peticiones GET, usado por la verificación de endpoints. */
    public Respuesta<?> get(String url, String cabecera) {
        Matcher m = Pattern.compile("^/api/mascotas/(\\d+)$").matcher(url);
        return switch (url) {
            case "/api/mascotas" -> llamar("GET", url, 200, () -> mascotas.catalogo(new FiltroCatalogo()
                    .disponibilidad(FiltroCatalogo.Disponibilidad.TODOS)));
            case "/api/solicitudes" -> llamar("GET", url, 200, () -> solicitudes.listarPara(auth.exigirToken(cabecera)));
            case "/api/usuarios" -> llamar("GET", url, 200, () -> usuarios.listar(auth.exigirToken(cabecera)));
            default -> m.matches()
                    ? llamar("GET", url, 200, () -> mascotas.obtener(Integer.parseInt(m.group(1))))
                    : llamar("GET", url, 404, () -> { throw ErrorApi.noEncontrado("Endpoint no encontrado."); });
        };
    }

    /** Equivalente al "Try it out" de Swagger del panel de administración (RF-10). */
    public List<String> verificarEndpoints(String cabecera) {
        String[][] casos = {
            {"/api/mascotas", "si", "200"}, {"/api/mascotas/1", "si", "200"},
            {"/api/solicitudes", "si", "200"}, {"/api/usuarios", "si", "200"},
            {"/api/usuarios", "no", "401"}, {"/api/mascotas/999", "si", "404"}};
        List<String> salida = new ArrayList<>();
        for (String[] c : casos) {
            Respuesta<?> r = get(c[0], c[1].equals("si") ? cabecera : null);
            boolean ok = String.valueOf(r.getCodigo()).equals(c[2]);
            salida.add(String.format("%s GET %-20s %s  esperado %s, obtenido %d %s",
                    ok ? "[OK]   " : "[FALLA]", c[0], c[1].equals("si") ? "con token" : "sin token",
                    c[2], r.getCodigo(), nombreHttp(r.getCodigo())));
        }
        return salida;
    }
}
