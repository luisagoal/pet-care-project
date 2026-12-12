package co.petcare.modelo;

/** Roles del sistema definidos en la arquitectura. */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    FUNDACION("Fundación"),
    ADOPTANTE("Adoptante");

    private final String etiqueta;

    Rol(String etiqueta) { this.etiqueta = etiqueta; }

    @Override
    public String toString() { return etiqueta; }
}
