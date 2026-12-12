package co.petcare.modelo;

/** Ciclo de vida de una mascota: Disponible -> En proceso -> Adoptado. */
public enum EstadoMascota {
    DISPONIBLE("Disponible"),
    EN_PROCESO("En proceso"),
    ADOPTADO("Adoptado");

    private final String etiqueta;

    EstadoMascota(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
