package co.petcare.modelo;

/** Ítems del carnet de salud de la mascota. */
public enum Salud {
    VACUNADO("Vacunado"), DESPARASITADO("Desparasitado"), ESTERILIZADO("Esterilizado");

    private final String etiqueta;

    Salud(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
