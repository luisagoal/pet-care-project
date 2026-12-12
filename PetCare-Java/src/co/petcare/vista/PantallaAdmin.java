package co.petcare.vista;

import co.petcare.api.ApiRest;
import co.petcare.modelo.EstadoMascota;
import co.petcare.modelo.Usuario;
import co.petcare.servicio.Sesion;
import java.util.List;

/** Panel de administración: indicadores, auditoría de usuarios, endpoints y registro HTTP. */
public class PantallaAdmin extends Pantalla {

    public PantallaAdmin(ApiRest api, Consola consola, Sesion sesion) { super(api, consola, sesion); }

    @Override
    public void mostrar() {
        while (true) {
            int op = consola.menu("Panel de administración",
                    List.of("Indicadores", "Auditoría de usuarios", "Activar / desactivar cuenta",
                            "Verificar endpoints (Swagger)", "Registro HTTP"), "Cerrar sesión");
            switch (op) {
                case 1 -> indicadores();
                case 2 -> usuarios();
                case 3 -> cambiarEstado();
                case 4 -> api.verificarEndpoints(cabecera()).forEach(consola::info);
                case 5 -> { consola.titulo("Registro HTTP"); api.getBitacora().forEach(x -> consola.info(x.toString())); }
                default -> { return; }
            }
        }
    }

    private void indicadores() {
        consola.titulo("Indicadores");
        for (EstadoMascota e : EstadoMascota.values())
            consola.info(String.format("%-11s %d", e, api.mascotas().contarPorEstado(e)));
    }

    private void usuarios() {
        atender(api.llamar("GET", "/api/usuarios", 200, () -> api.usuarios().listar(sesion.getUsuario())), lista -> {
            consola.titulo("Auditoría de usuarios");
            lista.forEach(u -> consola.info(u.toString()));
        });
    }

    private void cambiarEstado() {
        usuarios();
        int id = consola.leerEntero("Id del usuario (0 = volver)", 0, Integer.MAX_VALUE);
        if (id == 0) return;
        boolean activar = consola.leerEntero("1 = Activar, 2 = Desactivar", 1, 2) == 1;
        atender(api.llamar("PUT", "/api/usuarios/" + id, 200, () -> api.usuarios().cambiarEstado(sesion.getUsuario(), id, activar)),
                (Usuario u) -> consola.exito(u.getNombre() + (u.isActivo() ? " quedó activo." : " quedó desactivado.")));
    }
}
