package repository;

import model.Habitacion;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SOLID — SRP: Solo responsable de la persistencia de habitaciones.
 * SOLID — OCP: Implementa la interfaz; se puede reemplazar por una
 *              implementación con BD real sin cambiar nada más.
 * SOLID — LSP: Maneja Habitacion base, acepta cualquier subclase.
 */
public class HabitacionRepository implements Repositorio<Habitacion, Integer> {

    private final Map<Integer, Habitacion> almacenamiento = new LinkedHashMap<>();

    @Override
    public void guardar(Habitacion habitacion) {
        almacenamiento.put(habitacion.getNumero(), habitacion);
    }

    @Override
    public Optional<Habitacion> buscarPorId(Integer numero) {
        return Optional.ofNullable(almacenamiento.get(numero));
    }

    @Override
    public List<Habitacion> obtenerTodos() {
        return new ArrayList<>(almacenamiento.values());
    }

    @Override
    public void eliminar(Integer numero) {
        almacenamiento.remove(numero);
    }

    @Override
    public void actualizar(Habitacion habitacion) {
        if (almacenamiento.containsKey(habitacion.getNumero())) {
            almacenamiento.put(habitacion.getNumero(), habitacion);
        }
    }

    public List<Habitacion> obtenerDisponibles() {
        return almacenamiento.values().stream()
                .filter(h -> !h.isOcupada())
                .collect(Collectors.toList());
    }

    public List<Habitacion> obtenerPorTipo(String tipo) {
        return almacenamiento.values().stream()
                .filter(h -> h.getTipo().toLowerCase().contains(tipo.toLowerCase()))
                .collect(Collectors.toList());
    }
}
