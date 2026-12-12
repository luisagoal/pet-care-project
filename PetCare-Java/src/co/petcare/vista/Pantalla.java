package co.petcare.vista;

import co.petcare.api.ApiRest;
import co.petcare.api.Respuesta;
import co.petcare.modelo.Mascota;
import co.petcare.servicio.Sesion;
import java.util.function.Consumer;

/**
 * Clase base de los menús por rol. Cada subclase implementa mostrar()
 * (polimorfismo), igual que cada vista del prototipo era un componente.
 */
public abstract class Pantalla {
    protected final ApiRest api;
    protected final Consola consola;
    protected final Sesion sesion;

    protected Pantalla(ApiRest api, Consola consola, Sesion sesion) {
        this.api = api;
        this.consola = consola;
        this.sesion = sesion;
    }

    /** Muestra la pantalla hasta que el usuario elige salir. */
    public abstract void mostrar();

    protected String cabecera() { return sesion == null ? null : sesion.getCabecera(); }

    /** Muestra el aviso de éxito o de error de una respuesta, como los "toasts" del prototipo. */
    protected <T> boolean atender(Respuesta<T> r, Consumer<T> siExito) {
        if (r.esExitosa()) { siExito.accept(r.getDatos()); return true; }
        consola.error(r.getMensaje() + " (HTTP " + r.getCodigo() + ")");
        return false;
    }

    protected void detalleMascota(Mascota m) {
        var f = api.mascotas().fundacionDe(m);
        consola.titulo(m.getNombre() + "  " + m.getCodigo() + "  [" + m.getEstado() + "]");
        consola.info("Fundación: " + (f == null ? "-" : f));
        consola.info("Raza: " + m.getRaza() + " | Edad: " + m.getEdadTexto() + " (" + m.getEtapa() + ")");
        consola.info("Sexo: " + m.getSexo() + " | Tamaño: " + m.getTamano());
        consola.info("Carnet de salud: " + (m.getSalud().isEmpty() ? "sin registros" : m.getSalud()));
        consola.info(m.getDescripcion());
    }
}
