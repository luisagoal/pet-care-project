package co.petcare.servicio;

import co.petcare.excepciones.ErrorApi;
import co.petcare.modelo.*;
import co.petcare.repositorio.BaseDatos;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Postulación, consulta y evaluación de solicitudes (RF-05, RF-06, RF-08). */
public class ServicioSolicitudes {
    private final BaseDatos db;

    public ServicioSolicitudes(BaseDatos db) { this.db = db; }

    /** POST /api/solicitudes */
    public Solicitud postular(Usuario actor, int mascotaId, FormularioPostulacion formulario) {
        ServicioAutenticacion.exigirRol(actor, Rol.ADOPTANTE);
        Map<String, String> errores = formulario.validar();
        if (!errores.isEmpty()) throw new ErrorApi(400, String.join(" ", errores.values()));
        Mascota m = db.mascotas().buscarPorId(mascotaId)
                .orElseThrow(() -> ErrorApi.noEncontrado("Mascota no encontrada."));
        if (m.getEstado() == EstadoMascota.ADOPTADO)
            throw ErrorApi.conflicto(m.getNombre() + " ya fue adoptado.");
        boolean repetida = !db.solicitudes().filtrar(s -> s.getUsuarioId() == actor.getId()
                && s.getMascotaId() == mascotaId && s.estaPendiente()).isEmpty();
        if (repetida)
            throw ErrorApi.conflicto("Ya tienes una solicitud pendiente para " + m.getNombre() + ".");
        Solicitud s = db.solicitudes().guardar(new Solicitud(actor.getId(), mascotaId, LocalDate.now(), formulario));
        m.recibirPostulacion();
        db.guardar();
        return s;
    }

    /**
     * GET /api/solicitudes: el adoptante ve las suyas, la fundación las de sus
     * mascotas y el administrador todas. Ordenadas de la más reciente a la más antigua.
     */
    public List<Solicitud> listarPara(Usuario actor) {
        return db.solicitudes().filtrar(s -> switch (actor.getRol()) {
                    case ADOPTANTE -> s.getUsuarioId() == actor.getId();
                    case FUNDACION -> db.mascotas().buscarPorId(s.getMascotaId())
                            .map(m -> m.getFundacionId() == ((UsuarioFundacion) actor).getFundacionId()).orElse(false);
                    case ADMINISTRADOR -> true;
                }).stream()
                .sorted(Comparator.comparing(Solicitud::getFecha).thenComparing(Solicitud::getId).reversed())
                .toList();
    }

    /**
     * PUT /api/solicitudes/{id}. Al aprobar, la mascota pasa a Adoptado y las
     * demás solicitudes pendientes de esa mascota se rechazan. Al rechazar la
     * última pendiente, la mascota vuelve a Disponible.
     */
    public Solicitud evaluar(Usuario actor, int solicitudId, boolean aprobar) {
        ServicioAutenticacion.exigirRol(actor, Rol.FUNDACION, Rol.ADMINISTRADOR);
        Solicitud s = db.solicitudes().buscarPorId(solicitudId)
                .orElseThrow(() -> ErrorApi.noEncontrado("Solicitud no encontrada."));
        if (!s.estaPendiente()) throw ErrorApi.conflicto("La solicitud ya fue evaluada.");
        Mascota m = db.mascotas().buscarPorId(s.getMascotaId()).orElse(null);
        if (actor instanceof UsuarioFundacion uf && m != null && m.getFundacionId() != uf.getFundacionId())
            throw ErrorApi.prohibido("Esta mascota pertenece a otra fundación.");

        if (aprobar) {
            s.aprobar();
            if (m != null) {
                m.marcarAdoptada();
                db.solicitudes().filtrar(o -> o.getMascotaId() == m.getId() && o.estaPendiente())
                        .forEach(Solicitud::rechazar);
            }
        } else {
            s.rechazar();
            boolean quedan = m != null && !db.solicitudes()
                    .filtrar(o -> o.getMascotaId() == m.getId() && o.estaPendiente()).isEmpty();
            if (m != null && !quedan) m.liberar();
        }
        db.guardar();
        return s;
    }

    public Mascota mascotaDe(Solicitud s) { return db.mascotas().buscarPorId(s.getMascotaId()).orElse(null); }
    public Usuario adoptanteDe(Solicitud s) { return db.usuarios().buscarPorId(s.getUsuarioId()).orElse(null); }
}
