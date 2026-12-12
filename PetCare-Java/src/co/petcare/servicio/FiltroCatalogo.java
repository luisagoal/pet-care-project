package co.petcare.servicio;

import co.petcare.modelo.*;
import java.util.function.Predicate;

/** Filtros del catálogo (RF-02). Un campo en null significa "sin filtro". */
public class FiltroCatalogo implements Predicate<Mascota> {
    public enum Disponibilidad {
        SIN_ADOPTAR("Sin adoptar"), SOLO_DISPONIBLES("Solo disponibles"), ADOPTADOS("Adoptados"), TODOS("Todos");

        private final String etiqueta;

        Disponibilidad(String etiqueta) { this.etiqueta = etiqueta; }

        @Override
        public String toString() { return etiqueta; }
    }

    private String texto;
    private Etapa etapa;
    private Tamano tamano;
    private Salud salud;
    private Disponibilidad disponibilidad = Disponibilidad.SIN_ADOPTAR;

    public FiltroCatalogo texto(String t) { this.texto = t; return this; }
    public FiltroCatalogo etapa(Etapa e) { this.etapa = e; return this; }
    public FiltroCatalogo tamano(Tamano t) { this.tamano = t; return this; }
    public FiltroCatalogo salud(Salud s) { this.salud = s; return this; }
    public FiltroCatalogo disponibilidad(Disponibilidad d) { this.disponibilidad = d; return this; }

    @Override
    public boolean test(Mascota m) {
        boolean okEstado = switch (disponibilidad) {
            case SIN_ADOPTAR -> m.getEstado() != EstadoMascota.ADOPTADO;
            case SOLO_DISPONIBLES -> m.getEstado() == EstadoMascota.DISPONIBLE;
            case ADOPTADOS -> m.getEstado() == EstadoMascota.ADOPTADO;
            case TODOS -> true;
        };
        String q = texto == null ? "" : texto.trim().toLowerCase();
        boolean okTexto = q.isEmpty() || m.getNombre().toLowerCase().contains(q) || m.getRaza().toLowerCase().contains(q);
        return okEstado && okTexto
                && (etapa == null || m.getEtapa() == etapa)
                && (tamano == null || m.getTamano() == tamano)
                && (salud == null || m.getSalud().contains(salud));
    }
}
