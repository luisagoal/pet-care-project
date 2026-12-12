package co.petcare.repositorio;

import co.petcare.modelo.Entidad;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Contrato genérico de acceso a datos. Los servicios dependen de esta
 * interfaz y no de la implementación, de modo que la versión en memoria
 * se puede cambiar por una con JDBC/PostgreSQL sin tocar la lógica.
 */
public interface Repositorio<T extends Entidad> {
    List<T> listar();
    Optional<T> buscarPorId(int id);
    List<T> filtrar(Predicate<T> condicion);
    T guardar(T entidad);
    boolean eliminar(int id);
}
