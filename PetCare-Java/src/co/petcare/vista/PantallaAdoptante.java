package co.petcare.vista;

import co.petcare.api.ApiRest;
import co.petcare.modelo.Mascota;
import co.petcare.modelo.Solicitud;
import co.petcare.servicio.Sesion;
import java.util.List;

/** Menú del adoptante: catálogo y "Mis solicitudes" (RF-06). */
public class PantallaAdoptante extends Pantalla {

    public PantallaAdoptante(ApiRest api, Consola consola, Sesion sesion) { super(api, consola, sesion); }

    @Override
    public void mostrar() {
        while (true) {
            int op = consola.menu("Hola, " + sesion.getUsuario().getNombre(),
                    List.of("Ver catálogo", "Mis solicitudes"), "Cerrar sesión");
            switch (op) {
                case 1 -> new PantallaCatalogo(api, consola, sesion).mostrar();
                case 2 -> misSolicitudes();
                default -> { return; }
            }
        }
    }

    private void misSolicitudes() {
        atender(api.llamar("GET", "/api/solicitudes", 200,
                () -> api.solicitudes().listarPara(api.auth().exigirToken(cabecera()))), lista -> {
            consola.titulo("Mis solicitudes");
            if (lista.isEmpty()) consola.info("Aún no te has postulado a ninguna mascota.");
            for (Solicitud s : lista) {
                Mascota m = api.solicitudes().mascotaDe(s);
                consola.info(String.format("#%d %-8s %s  %-9s %s", s.getId(), m == null ? "(eliminada)" : m.getNombre(),
                        s.getFecha(), s.getEstado(), s.getEstado().getMensaje()));
            }
        });
    }
}
