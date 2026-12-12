package co.petcare.servicio;

import co.petcare.excepciones.ErrorApi;
import co.petcare.modelo.*;
import co.petcare.repositorio.BaseDatos;
import java.util.List;
import java.util.Set;

/** Catálogo y CRUD de mascotas (RF-01, RF-02, RF-07). */
public class ServicioMascotas {
    private final BaseDatos db;

    public ServicioMascotas(BaseDatos db) { this.db = db; }

    /** GET /api/mascotas con filtros. */
    public List<Mascota> catalogo(FiltroCatalogo filtro) {
        return db.mascotas().filtrar(filtro);
    }

    public long contarPorEstado(EstadoMascota estado) {
        return db.mascotas().filtrar(m -> m.getEstado() == estado).size();
    }

    /** GET /api/mascotas/{id} */
    public Mascota obtener(int id) {
        return db.mascotas().buscarPorId(id)
                .orElseThrow(() -> ErrorApi.noEncontrado("Mascota no encontrada."));
    }

    public Fundacion fundacionDe(Mascota m) {
        return db.fundaciones().buscarPorId(m.getFundacionId()).orElse(null);
    }

    public List<Mascota> deFundacion(int fundacionId) {
        return db.mascotas().filtrar(m -> m.getFundacionId() == fundacionId);
    }

    /** POST /api/mascotas */
    public Mascota crear(Usuario actor, String nombre, String raza, int edadMeses, String sexo,
                         Tamano tamano, Set<Salud> salud, String descripcion) {
        ServicioAutenticacion.exigirRol(actor, Rol.FUNDACION, Rol.ADMINISTRADOR);
        int fundacion = actor instanceof UsuarioFundacion uf ? uf.getFundacionId() : 1;
        Mascota m = db.mascotas().guardar(new Mascota(nombre, raza, edadMeses, sexo, tamano, salud, descripcion, fundacion));
        db.guardar();
        return m;
    }

    /** PUT /api/mascotas/{id} */
    public Mascota actualizar(Usuario actor, int id, String nombre, String raza, int edadMeses, String sexo,
                              Tamano tamano, Set<Salud> salud, String descripcion) {
        Mascota m = obtenerPropia(actor, id);
        m.actualizar(nombre, raza, edadMeses, sexo, tamano, salud, descripcion);
        db.guardar();
        return m;
    }

    /** DELETE /api/mascotas/{id}: no se borra si tiene solicitudes pendientes (RNF-04). */
    public void eliminar(Usuario actor, int id) {
        obtenerPropia(actor, id);
        boolean pendientes = !db.solicitudes().filtrar(s -> s.getMascotaId() == id && s.estaPendiente()).isEmpty();
        if (pendientes) throw ErrorApi.conflicto("No se puede eliminar: tiene solicitudes pendientes.");
        db.mascotas().eliminar(id);
        db.guardar();
    }

    /** Una fundación solo modifica las mascotas que le pertenecen. */
    private Mascota obtenerPropia(Usuario actor, int id) {
        ServicioAutenticacion.exigirRol(actor, Rol.FUNDACION, Rol.ADMINISTRADOR);
        Mascota m = obtener(id);
        if (actor instanceof UsuarioFundacion uf && m.getFundacionId() != uf.getFundacionId())
            throw ErrorApi.prohibido("Esta mascota pertenece a otra fundación.");
        return m;
    }
}
