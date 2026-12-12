package co.petcare.modelo;

/** Fundación aliada que publica mascotas en el catálogo. */
public class Fundacion extends Entidad {
    private static final long serialVersionUID = 1L;
    private final String nombre;
    private final String ciudad;

    public Fundacion(int id, String nombre, String ciudad) {
        setId(id);
        this.nombre = nombre;
        this.ciudad = ciudad;
    }

    public String getNombre() { return nombre; }
    public String getCiudad() { return ciudad; }

    @Override
    public String toString() { return nombre + " · " + ciudad; }
}
