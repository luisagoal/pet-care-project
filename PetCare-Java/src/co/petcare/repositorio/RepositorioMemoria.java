package co.petcare.repositorio;

import co.petcare.modelo.Entidad;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementación en memoria con id autoincremental (como SERIAL en PostgreSQL). */
public class RepositorioMemoria<T extends Entidad> implements Repositorio<T>, Serializable {
    private static final long serialVersionUID = 1L;
    private final List<T> datos = new ArrayList<>();
    private int ultimoId = 0;

    @Override
    public List<T> listar() { return new ArrayList<>(datos); }

    @Override
    public Optional<T> buscarPorId(int id) {
        return datos.stream().filter(e -> e.getId() == id).findFirst();
    }

    @Override
    public List<T> filtrar(Predicate<T> condicion) {
        return datos.stream().filter(condicion).toList();
    }

    @Override
    public T guardar(T entidad) {
        if (entidad.getId() == 0) {
            entidad.setId(++ultimoId);
            datos.add(entidad);
        } else {
            ultimoId = Math.max(ultimoId, entidad.getId());
            if (buscarPorId(entidad.getId()).isEmpty()) datos.add(entidad);
        }
        return entidad;
    }

    @Override
    public boolean eliminar(int id) { return datos.removeIf(e -> e.getId() == id); }
}
