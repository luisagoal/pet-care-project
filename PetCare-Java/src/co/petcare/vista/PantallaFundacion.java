package co.petcare.vista;

import co.petcare.api.ApiRest;
import co.petcare.modelo.*;
import co.petcare.servicio.Sesion;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Panel de fundación: CRUD de mascotas (RF-07) y evaluación de solicitudes (RF-08). */
public class PantallaFundacion extends Pantalla {

    public PantallaFundacion(ApiRest api, Consola consola, Sesion sesion) { super(api, consola, sesion); }

    private UsuarioFundacion fundacion() { return (UsuarioFundacion) sesion.getUsuario(); }

    @Override
    public void mostrar() {
        while (true) {
            int op = consola.menu("Panel de fundación · " + sesion.getUsuario().getNombre(),
                    List.of("Mis mascotas", "Registrar mascota", "Editar mascota", "Eliminar mascota", "Solicitudes"),
                    "Cerrar sesión");
            switch (op) {
                case 1 -> listar();
                case 2 -> registrar();
                case 3 -> editar();
                case 4 -> eliminar();
                case 5 -> solicitudes();
                default -> { return; }
            }
        }
    }

    private void listar() {
        consola.titulo("Mascotas de la fundación");
        api.mascotas().deFundacion(fundacion().getFundacionId()).forEach(m -> consola.info(m.toString()));
    }

    private Set<Salud> leerSalud() {
        Set<Salud> s = EnumSet.noneOf(Salud.class);
        for (Salud x : Salud.values()) if (consola.confirmar("¿" + x + "?")) s.add(x);
        return s;
    }

    private void registrar() {
        consola.titulo("Registrar mascota");
        String nombre = consola.leer("Nombre");
        String raza = consola.leer("Raza");
        int edad = consola.leerEntero("Edad en meses", 0, 300);
        String sexo = consola.leerEntero("Sexo (1=Macho, 2=Hembra)", 1, 2) == 1 ? "Macho" : "Hembra";
        Tamano tam = consola.elegir("Tamaño", Tamano.values(), false);
        Set<Salud> salud = leerSalud();
        String desc = consola.leer("Descripción");
        atender(api.llamar("POST", "/api/mascotas", 201,
                        () -> api.mascotas().crear(sesion.getUsuario(), nombre, raza, edad, sexo, tam, salud, desc)),
                m -> consola.exito(m.getNombre() + " quedó publicado en el catálogo con el código " + m.getCodigo() + "."));
    }

    private void editar() {
        listar();
        int id = consola.leerEntero("Id de la mascota a editar (0 = volver)", 0, Integer.MAX_VALUE);
        if (id == 0) return;
        var actual = api.llamar("GET", "/api/mascotas/" + id, 200, () -> api.mascotas().obtener(id));
        atender(actual, m -> {
            String nombre = valorOActual("Nombre", m.getNombre());
            String raza = valorOActual("Raza", m.getRaza());
            String edadTxt = valorOActual("Edad en meses", String.valueOf(m.getEdadMeses()));
            int edad = edadTxt.matches("\\d+") ? Integer.parseInt(edadTxt) : m.getEdadMeses();
            Tamano tam = consola.elegir("Tamaño (0 = mantener)", Tamano.values(), true);
            Set<Salud> salud = consola.confirmar("¿Actualizar el carnet de salud?") ? leerSalud() : m.getSalud();
            String desc = valorOActual("Descripción", m.getDescripcion());
            atender(api.llamar("PUT", "/api/mascotas/" + id, 200, () -> api.mascotas().actualizar(sesion.getUsuario(), id,
                            nombre, raza, edad, m.getSexo(), tam == null ? m.getTamano() : tam, salud, desc)),
                    x -> consola.exito(x.getNombre() + " se actualizó."));
        });
    }

    private String valorOActual(String etiqueta, String actual) {
        String v = consola.leer(etiqueta + " [" + actual + "]");
        return v.isEmpty() ? actual : v;
    }

    private void eliminar() {
        listar();
        int id = consola.leerEntero("Id de la mascota a eliminar (0 = volver)", 0, Integer.MAX_VALUE);
        if (id == 0 || !consola.confirmar("¿Seguro que deseas eliminarla? Esta acción no se puede deshacer")) return;
        atender(api.llamar("DELETE", "/api/mascotas/" + id, 200, () -> { api.mascotas().eliminar(sesion.getUsuario(), id); return id; }),
                x -> consola.exito("La mascota se eliminó del catálogo."));
    }

    private void solicitudes() {
        var r = api.llamar("GET", "/api/solicitudes", 200,
                () -> api.solicitudes().listarPara(api.auth().exigirToken(cabecera())));
        atender(r, lista -> {
            consola.titulo("Solicitudes recibidas");
            for (Solicitud s : lista) {
                Mascota m = api.solicitudes().mascotaDe(s);
                Usuario a = api.solicitudes().adoptanteDe(s);
                consola.info(String.format("#%d %s → %s  %s  [%s]", s.getId(), a.getNombre(),
                        m == null ? "(eliminada)" : m.getNombre(), s.getFecha(), s.getEstado()));
                consola.info(String.format("    Cel: %s | %s | Patio: %s | Solo: %d h | Otras: %s",
                        s.getTelefono(), s.getVivienda(), s.isPatio() ? "Sí" : "No", s.getHorasSolo(), s.getOtrasMascotas()));
                consola.info("    Motivo: " + s.getMotivo());
            }
            int id = consola.leerEntero("Id de la solicitud a evaluar (0 = volver)", 0, Integer.MAX_VALUE);
            if (id == 0) return;
            boolean aprobar = consola.leerEntero("1 = Aprobar, 2 = Rechazar", 1, 2) == 1;
            atender(api.llamar("PUT", "/api/solicitudes/" + id, 200,
                            () -> api.solicitudes().evaluar(sesion.getUsuario(), id, aprobar)),
                    s -> consola.exito("Solicitud #" + s.getId() + (aprobar ? " aprobada: la mascota pasa a Adoptado." : " rechazada.")));
        });
    }
}
