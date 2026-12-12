package co.petcare.servicio;

import co.petcare.excepciones.ErrorApi;
import co.petcare.modelo.Rol;
import co.petcare.modelo.Usuario;
import co.petcare.repositorio.BaseDatos;
import java.util.List;

/** Auditoría de usuarios del panel de administración (RF-09). */
public class ServicioUsuarios {
    private final BaseDatos db;

    public ServicioUsuarios(BaseDatos db) { this.db = db; }

    /** GET /api/usuarios */
    public List<Usuario> listar(Usuario actor) {
        ServicioAutenticacion.exigirRol(actor, Rol.ADMINISTRADOR);
        return db.usuarios().listar();
    }

    /** PUT /api/usuarios/{id}: activa o desactiva una cuenta. */
    public Usuario cambiarEstado(Usuario actor, int id, boolean activo) {
        ServicioAutenticacion.exigirRol(actor, Rol.ADMINISTRADOR);
        Usuario u = db.usuarios().buscarPorId(id)
                .orElseThrow(() -> ErrorApi.noEncontrado("Usuario no encontrado."));
        if (u.getId() == actor.getId()) throw ErrorApi.conflicto("No puedes desactivar tu propia cuenta.");
        u.setActivo(activo);
        db.guardar();
        return u;
    }
}
