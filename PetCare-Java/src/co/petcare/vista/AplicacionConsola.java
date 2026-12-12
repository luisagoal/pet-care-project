package co.petcare.vista;

import co.petcare.api.ApiRest;
import co.petcare.servicio.Sesion;
import java.util.List;

/**
 * Menú principal (visitante) y enrutamiento por rol después de iniciar sesión,
 * equivalente al componente App y a RutaProtegida del prototipo.
 */
public class AplicacionConsola {
    private final ApiRest api;
    private final Consola consola = new Consola();

    public AplicacionConsola(ApiRest api) { this.api = api; }

    public void iniciar() {
        System.out.println("PetCare App · Adopción responsable de caninos");
        try {
            while (true) {
                int op = consola.menu("Menú principal", List.of("Ver catálogo", "Iniciar sesión", "Crear cuenta de adoptante"), "Salir");
                switch (op) {
                    case 1 -> new PantallaCatalogo(api, consola, null).mostrar();
                    case 2 -> iniciarSesion();
                    case 3 -> registrarse();
                    default -> { System.out.println("¡Hasta pronto!"); return; }
                }
            }
        } catch (Consola.FinDeEntrada fin) {
            System.out.println("\nEntrada cerrada. ¡Hasta pronto!");
        }
    }

    private void iniciarSesion() {
        consola.titulo("Iniciar sesión");
        consola.info("Cuentas de prueba (contraseña petcare123): adoptante@petcare.co, fundacion@petcare.co, admin@petcare.co");
        String correo = consola.leer("Correo");
        String clave = consola.leer("Contraseña");
        var r = api.llamar("POST", "/api/login", 200, () -> api.auth().iniciarSesion(correo, clave));
        if (r.esExitosa()) {
            consola.exito("Bienvenido, " + r.getDatos().getUsuario().getNombre() + ".");
            abrirPanel(r.getDatos());
        } else {
            consola.error(r.getMensaje());
        }
    }

    private void registrarse() {
        consola.titulo("Crear cuenta de adoptante");
        String nombre = consola.leer("Nombre completo");
        String correo = consola.leer("Correo");
        String ciudad = consola.leer("Ciudad o municipio");
        String clave = consola.leer("Contraseña (mín. 8 caracteres y un número)");
        String confirmar = consola.leer("Confirmar contraseña");
        var errores = co.petcare.servicio.ServicioAutenticacion.validarRegistro(nombre, correo, ciudad, clave, confirmar);
        if (!errores.isEmpty()) { consola.errores(errores); return; }
        var r = api.llamar("POST", "/api/usuarios", 201, () -> api.auth().registrar(nombre, correo, ciudad, clave, confirmar));
        if (r.esExitosa()) {
            consola.exito("Cuenta creada. Ya puedes postularte a una adopción.");
            abrirPanel(r.getDatos());
        } else {
            consola.error(r.getMensaje());
        }
    }

    /** Polimorfismo: cada rol recibe su propia pantalla. */
    private void abrirPanel(Sesion s) {
        Pantalla p = switch (s.getUsuario().getRol()) {
            case ADOPTANTE -> new PantallaAdoptante(api, consola, s);
            case FUNDACION -> new PantallaFundacion(api, consola, s);
            case ADMINISTRADOR -> new PantallaAdmin(api, consola, s);
        };
        p.mostrar();
        consola.exito("Sesión cerrada.");
    }
}
