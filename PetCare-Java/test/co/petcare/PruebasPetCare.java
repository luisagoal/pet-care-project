package co.petcare;

import co.petcare.api.ApiRest;
import co.petcare.excepciones.ErrorApi;
import co.petcare.modelo.*;
import co.petcare.repositorio.BaseDatos;
import co.petcare.servicio.FiltroCatalogo;
import co.petcare.servicio.ServicioAutenticacion;
import co.petcare.servicio.Sesion;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;

/**
 * Casos de prueba automatizados de la versión Java. Se ejecutan sin
 * librerías externas: java -cp out co.petcare.PruebasPetCare
 */
public class PruebasPetCare {
    private static int ok = 0, fallas = 0;

    interface Caso { void ejecutar() throws Exception; }

    static void prueba(String id, String nombre, Caso c) {
        try {
            c.ejecutar();
            ok++;
            System.out.printf("[OK]    %-6s %s%n", id, nombre);
        } catch (Throwable t) {
            fallas++;
            System.out.printf("[FALLA] %-6s %s -> %s%n", id, nombre, t);
        }
    }

    static void verificar(boolean condicion, String mensaje) { if (!condicion) throw new AssertionError(mensaje); }

    static int codigoDe(Runnable r) {
        try { r.run(); return 200; } catch (ErrorApi e) { return e.getCodigo(); }
    }

    static FormularioPostulacion formValido() {
        return new FormularioPostulacion("310 555 0142", "Casa", true, "", 3,
                "Tengo tiempo y espacio para cuidar a un perro adulto.", true);
    }

    public static void main(String[] args) throws Exception {
        prueba("CP-01", "El catálogo lista las mascotas no adoptadas", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            verificar(api.mascotas().catalogo(new FiltroCatalogo()).size() == 8, "deben ser 8");
        });
        prueba("CP-02", "Filtrar por tamaño Grande y etapa Senior", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            var l = api.mascotas().catalogo(new FiltroCatalogo().tamano(Tamano.GRANDE).etapa(Etapa.SENIOR));
            verificar(l.size() == 1 && l.get(0).getNombre().equals("Rocky"), "solo Rocky");
        });
        prueba("CP-03", "Buscar por raza sin distinguir mayúsculas", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            verificar(api.mascotas().catalogo(new FiltroCatalogo().texto("LABRADOR")).size() == 1, "un labrador");
        });
        prueba("CP-04", "Ruta privada sin token responde 401", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            verificar(api.get("/api/usuarios", null).getCodigo() == 401, "401");
        });
        prueba("CP-05", "Inicio de sesión correcto por rol", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Sesion s = api.auth().iniciarSesion("ADMIN@petcare.co ", "petcare123");
            verificar(s.getUsuario().getRol() == Rol.ADMINISTRADOR, "rol admin");
            verificar(s.getUsuario().getVistaInicio().equals("panel-admin"), "vista admin");
        });
        prueba("CP-05b", "Contraseña incorrecta responde 401", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            verificar(codigoDe(() -> api.auth().iniciarSesion("admin@petcare.co", "x")) == 401, "401");
        });
        prueba("CP-06", "Registro válido crea un Adoptante", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Sesion s = api.auth().registrar("Camila Ruiz", "camila@correo.co", "Bogotá", "clave2026", "clave2026");
            verificar(s.getUsuario() instanceof Adoptante, "adoptante");
        });
        prueba("CP-07", "Correo duplicado responde 409", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            verificar(codigoDe(() -> api.auth().registrar("Otra", "adoptante@petcare.co", "Cali", "clave2026", "clave2026")) == 409, "409");
        });
        prueba("CP-08", "Contraseña débil es rechazada", () -> {
            var e = ServicioAutenticacion.validarRegistro("Ana", "ana@correo.co", "Cali", "corta", "corta");
            verificar(e.containsKey("contrasena"), "error de contraseña");
        });
        prueba("CP-09", "Postulación válida queda Pendiente y la mascota En proceso", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario laura = api.auth().iniciarSesion("adoptante@petcare.co", "petcare123").getUsuario();
            Solicitud s = api.solicitudes().postular(laura, 1, formValido());
            verificar(s.getEstado() == EstadoSolicitud.PENDIENTE, "pendiente");
            verificar(api.mascotas().obtener(1).getEstado() == EstadoMascota.EN_PROCESO, "en proceso");
        });
        prueba("CP-09b", "Formulario inválido devuelve un error por campo", () -> {
            var f = new FormularioPostulacion("123", "", null, "", 30, "corto", false);
            verificar(f.validar().size() == 6, "seis errores");
        });
        prueba("CP-10", "Postulación duplicada responde 409", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario laura = api.auth().iniciarSesion("adoptante@petcare.co", "petcare123").getUsuario();
            api.solicitudes().postular(laura, 1, formValido());
            verificar(codigoDe(() -> api.solicitudes().postular(laura, 1, formValido())) == 409, "409");
        });
        prueba("CP-12", "No se puede postular a una mascota adoptada", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario laura = api.auth().iniciarSesion("adoptante@petcare.co", "petcare123").getUsuario();
            verificar(codigoDe(() -> api.solicitudes().postular(laura, 4, formValido())) == 409, "409");
        });
        prueba("CP-13", "Un adoptante no puede crear mascotas (403)", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario laura = api.auth().iniciarSesion("adoptante@petcare.co", "petcare123").getUsuario();
            verificar(codigoDe(() -> api.mascotas().crear(laura, "X", "Criollo", 3, "Macho", Tamano.PEQUENO,
                    EnumSet.noneOf(Salud.class), "")) == 403, "403");
        });
        prueba("CP-15", "La fundación registra una mascota", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            Mascota m = api.mascotas().crear(f, "Simón", "Criollo", 10, "Macho", Tamano.MEDIANO, EnumSet.of(Salud.VACUNADO), "Nuevo");
            verificar(m.getId() == 10 && m.getFundacionId() == 1 && m.getCodigo().equals("PC-0010"), "id 10, fundación 1");
        });
        prueba("CP-16", "La fundación edita su mascota", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            api.mascotas().actualizar(f, 1, "Toby", "Criollo", 25, "Macho", Tamano.MEDIANO, EnumSet.of(Salud.VACUNADO, Salud.ESTERILIZADO), "Editado");
            verificar(api.mascotas().obtener(1).getSalud().contains(Salud.ESTERILIZADO), "esterilizado");
        });
        prueba("CP-17", "Una fundación no edita mascotas de otra (403)", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            verificar(codigoDe(() -> api.mascotas().eliminar(f, 5)) == 403, "403");
        });
        prueba("CP-18", "No se elimina una mascota con solicitudes pendientes (409)", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            verificar(codigoDe(() -> api.mascotas().eliminar(f, 2)) == 409, "409");
        });
        prueba("CP-19", "Se elimina una mascota sin solicitudes", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            api.mascotas().eliminar(f, 3);
            verificar(codigoDe(() -> api.mascotas().obtener(3)) == 404, "404 tras borrar");
        });
        prueba("CP-20", "Aprobar adopta la mascota y rechaza las demás pendientes", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario laura = api.auth().iniciarSesion("adoptante@petcare.co", "petcare123").getUsuario();
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            Solicitud otra = api.solicitudes().postular(laura, 2, formValido());
            api.solicitudes().evaluar(f, 1, true);
            verificar(api.mascotas().obtener(2).getEstado() == EstadoMascota.ADOPTADO, "adoptado");
            verificar(otra.getEstado() == EstadoSolicitud.RECHAZADA, "la otra rechazada");
        });
        prueba("CP-21", "Rechazar la última pendiente devuelve la mascota a Disponible", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario f = api.auth().iniciarSesion("fundacion@petcare.co", "petcare123").getUsuario();
            api.solicitudes().evaluar(f, 1, false);
            verificar(api.mascotas().obtener(2).getEstado() == EstadoMascota.DISPONIBLE, "disponible");
            verificar(codigoDe(() -> api.solicitudes().evaluar(f, 1, true)) == 409, "ya evaluada");
        });
        prueba("CP-22", "El administrador desactiva una cuenta y esta no puede ingresar", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario admin = api.auth().iniciarSesion("admin@petcare.co", "petcare123").getUsuario();
            api.usuarios().cambiarEstado(admin, 4, false);
            verificar(codigoDe(() -> api.auth().iniciarSesion("andres.rojas@correo.co", "petcare123")) == 403, "403");
            verificar(codigoDe(() -> api.usuarios().cambiarEstado(admin, admin.getId(), false)) == 409, "no a sí mismo");
        });
        prueba("CP-23", "Verificación de endpoints: los 6 casos dan el código esperado", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Sesion s = api.auth().iniciarSesion("admin@petcare.co", "petcare123");
            verificar(api.verificarEndpoints(s.getCabecera()).stream().allMatch(l -> l.startsWith("[OK]")), "todos OK");
            verificar(api.getBitacora().size() == 6, "6 registros HTTP");
        });
        prueba("CP-25", "Cada adoptante ve solo sus solicitudes", () -> {
            ApiRest api = new ApiRest(BaseDatos.semilla());
            Usuario laura = api.auth().iniciarSesion("adoptante@petcare.co", "petcare123").getUsuario();
            var l = api.solicitudes().listarPara(laura);
            verificar(l.size() == 1 && l.get(0).getUsuarioId() == laura.getId(), "una propia");
        });
        prueba("CP-26", "Los datos persisten al cerrar y volver a abrir", () -> {
            Path tmp = Files.createTempFile("petcare", ".dat");
            Files.delete(tmp);
            BaseDatos db = BaseDatos.abrir(tmp);
            new ApiRest(db).auth().registrar("Persistente", "p@correo.co", "Tunja", "clave2026", "clave2026");
            BaseDatos otra = BaseDatos.abrir(tmp);
            verificar(otra.usuarios().listar().size() == 6, "6 usuarios tras reabrir");
            Files.deleteIfExists(tmp);
        });

        System.out.printf("%nResultado: %d casos aprobados, %d fallidos.%n", ok, fallas);
        if (fallas > 0) System.exit(1);
    }
}
