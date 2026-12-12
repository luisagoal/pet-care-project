package co.petcare.modelo;

import java.io.Serializable;

/**
 * Clase base de todas las entidades persistentes del sistema.
 * Equivale a la columna "id" que comparten las tablas de PostgreSQL.
 */
public abstract class Entidad implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;

    public int getId() { return id; }

    /** Solo el repositorio asigna el identificador al guardar. */
    public void setId(int id) { this.id = id; }
}
