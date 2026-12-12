package co.petcare.vista;

import co.petcare.api.ApiRest;
import co.petcare.modelo.*;
import co.petcare.servicio.FiltroCatalogo;
import co.petcare.servicio.Sesion;
import java.util.List;

/** Catálogo con filtros y perfil de mascota; si es adoptante, permite postularse. */
public class PantallaCatalogo extends Pantalla {

    public PantallaCatalogo(ApiRest api, Consola consola, Sesion sesion) { super(api, consola, sesion); }

    @Override
    public void mostrar() {
        consola.titulo("Catálogo PetCare");
        consola.info(api.mascotas().contarPorEstado(EstadoMascota.DISPONIBLE) + " disponibles · "
                + api.mascotas().contarPorEstado(EstadoMascota.EN_PROCESO) + " en proceso");
        FiltroCatalogo filtro = new FiltroCatalogo();
        if (consola.confirmar("¿Aplicar filtros?")) {
            filtro.texto(consola.leer("Buscar por nombre o raza (Enter = todos)"))
                  .etapa(consola.elegir("Edad", Etapa.values(), true))
                  .tamano(consola.elegir("Tamaño", Tamano.values(), true))
                  .salud(consola.elegir("Estado de salud", Salud.values(), true));
            var d = consola.elegir("Disponibilidad", FiltroCatalogo.Disponibilidad.values(), true);
            if (d != null) filtro.disponibilidad(d);
        }
        atender(api.llamar("GET", "/api/mascotas", 200, () -> api.mascotas().catalogo(filtro)), this::listar);
    }

    private void listar(List<Mascota> lista) {
        if (lista.isEmpty()) { consola.info("Ningún perro coincide con esos filtros."); return; }
        consola.info(lista.size() + (lista.size() == 1 ? " perro" : " perros") + " en el catálogo");
        lista.forEach(m -> consola.info(m.toString()));
        int id = consola.leerEntero("Id de la mascota para ver su perfil (0 = volver)", 0, Integer.MAX_VALUE);
        if (id == 0) return;
        atender(api.llamar("GET", "/api/mascotas/" + id, 200, () -> api.mascotas().obtener(id)), this::perfil);
    }

    private void perfil(Mascota m) {
        detalleMascota(m);
        if (m.getEstado() == EstadoMascota.ADOPTADO) {
            consola.info(m.getNombre() + " ya encontró un hogar.");
        } else if (sesion == null) {
            consola.info("Para postularte necesitas una cuenta de adoptante: inicia sesión o regístrate.");
        } else if (sesion.getUsuario().getRol() != Rol.ADOPTANTE) {
            consola.info("Estás conectado como " + sesion.getUsuario().getRol() + ". Solo los adoptantes se postulan.");
        } else if (consola.confirmar("¿Quieres adoptar a " + m.getNombre() + "?")) {
            postular(m);
        }
    }

    private void postular(Mascota m) {
        consola.titulo("Formulario de postulación para " + m.getNombre());
        FormularioPostulacion f;
        do {
            String telefono = consola.leer("Celular de contacto");
            String vivienda = consola.leer("Tipo de vivienda (Casa/Apartamento/Finca)");
            String patio = consola.leer("¿Tiene patio o zona verde? (Sí/No)").toLowerCase();
            String horas = consola.leer("Horas que pasaría solo al día");
            String otras = consola.leer("Otras mascotas en casa (opcional)");
            String motivo = consola.leer("¿Por qué quieres adoptar? (mínimo 30 caracteres)");
            boolean seguimiento = consola.confirmar("¿Aceptas el seguimiento post-adopción de 6 meses?");
            f = new FormularioPostulacion(telefono, vivienda,
                    patio.startsWith("s") ? Boolean.TRUE : patio.startsWith("n") ? Boolean.FALSE : null,
                    otras, horas.matches("\\d+") ? Integer.valueOf(horas) : null, motivo, seguimiento);
            consola.errores(f.validar());
        } while (!f.validar().isEmpty() && consola.confirmar("¿Corregir el formulario?"));
        if (!f.validar().isEmpty()) return;
        final FormularioPostulacion datos = f;
        atender(api.llamar("POST", "/api/solicitudes", 201, () ->
                        api.solicitudes().postular(sesion.getUsuario(), m.getId(), datos)),
                s -> consola.exito("Postulación enviada. Verás su estado en «Mis solicitudes»."));
    }
}
