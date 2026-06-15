package repository;

import java.util.List;
import java.util.Optional;

/**
 * SOLID — OCP: Interfaz genérica de repositorio.
 *   Se puede agregar cualquier implementación (memoria, archivo, BD)
 *   sin cambiar el código cliente.
 *
 * SOLID — SRP: Solo define operaciones de persistencia, nada más.
 *
 * SOLID — ISP (Interface Segregation): La interfaz expone únicamente
 *   las operaciones CRUD comunes a todas las entidades. Operaciones
 *   específicas se agregan en las subinterfaces de cada repositorio.
 */
public interface Repositorio<T, ID> {
    void guardar(T entidad);
    Optional<T> buscarPorId(ID id);
    List<T> obtenerTodos();
    void eliminar(ID id);
    void actualizar(T entidad);
}
