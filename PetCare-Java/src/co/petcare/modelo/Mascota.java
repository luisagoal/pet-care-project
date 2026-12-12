package co.petcare.modelo;

import java.util.EnumSet;
import java.util.Set;

/**
 * Perfil de un canino. Encapsula las transiciones de estado para que
 * ninguna otra clase pueda dejar la mascota en un estado inválido.
 */
public class Mascota extends Entidad {
    private static final long serialVersionUID = 1L;
    private String nombre;
    private String raza;
    private int edadMeses;
    private String sexo;
    private Tamano tamano;
    private final EnumSet<Salud> salud = EnumSet.noneOf(Salud.class);
    private EstadoMascota estado = EstadoMascota.DISPONIBLE;
    private String descripcion;
    private int fundacionId;

    public Mascota(String nombre, String raza, int edadMeses, String sexo, Tamano tamano,
                   Set<Salud> salud, String descripcion, int fundacionId) {
        actualizar(nombre, raza, edadMeses, sexo, tamano, salud, descripcion);
        this.fundacionId = fundacionId;
    }

    /** Usado por el CRUD (PUT /api/mascotas/{id}). No cambia id, fundación ni estado. */
    public final void actualizar(String nombre, String raza, int edadMeses, String sexo,
                                 Tamano tamano, Set<Salud> salud, String descripcion) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        if (edadMeses < 0 || edadMeses > 300) throw new IllegalArgumentException("La edad debe estar entre 0 y 300 meses.");
        this.nombre = nombre.trim();
        this.raza = raza.trim();
        this.edadMeses = edadMeses;
        this.sexo = sexo;
        this.tamano = tamano;
        this.salud.clear();
        this.salud.addAll(salud);
        this.descripcion = descripcion;
    }

    /** Al recibir una postulación, una mascota disponible pasa a "En proceso". */
    public void recibirPostulacion() {
        if (estado == EstadoMascota.DISPONIBLE) estado = EstadoMascota.EN_PROCESO;
    }

    public void marcarAdoptada() { estado = EstadoMascota.ADOPTADO; }

    /** Si todas sus solicitudes se rechazan, vuelve a estar disponible. */
    public void liberar() {
        if (estado == EstadoMascota.EN_PROCESO) estado = EstadoMascota.DISPONIBLE;
    }

    public Etapa getEtapa() { return Etapa.desdeMeses(edadMeses); }

    public String getEdadTexto() {
        if (edadMeses < 12) return edadMeses + (edadMeses == 1 ? " mes" : " meses");
        int a = edadMeses / 12;
        return a + (a == 1 ? " año" : " años");
    }

    /** Código visible en las tarjetas del catálogo, por ejemplo PC-0007. */
    public String getCodigo() { return String.format("PC-%04d", getId()); }

    public String getNombre() { return nombre; }
    public String getRaza() { return raza; }
    public int getEdadMeses() { return edadMeses; }
    public String getSexo() { return sexo; }
    public Tamano getTamano() { return tamano; }
    public Set<Salud> getSalud() { return EnumSet.copyOf(salud); }
    public EstadoMascota getEstado() { return estado; }
    public String getDescripcion() { return descripcion; }
    public int getFundacionId() { return fundacionId; }

    @Override
    public String toString() {
        return String.format("%s  %-7s %-22s %-9s %-7s %-8s %s", getCodigo(), nombre, raza,
                getEdadTexto(), sexo, tamano, estado);
    }
}
