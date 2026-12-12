package co.petcare.modelo;

public enum Tamano {
    PEQUENO("Pequeño"), MEDIANO("Mediano"), GRANDE("Grande");

    private final String etiqueta;

    Tamano(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
