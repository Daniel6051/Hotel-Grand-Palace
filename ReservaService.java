package repository;

import model.Huesped;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SOLID — SRP: Solo responsable de la persistencia de huéspedes.
 * SOLID — OCP: Implementación en memoria, reemplazable sin modificar consumidores.
 */
public class HuespedRepository implements Repositorio<Huesped, String> {

    private final Map<String, Huesped> almacenamiento = new LinkedHashMap<>();

    @Override
    public void guardar(Huesped huesped) {
        almacenamiento.put(huesped.getDni(), huesped);
    }

    @Override
    public Optional<Huesped> buscarPorId(String dni) {
        return Optional.ofNullable(almacenamiento.get(dni));
    }

    @Override
    public List<Huesped> obtenerTodos() {
        return new ArrayList<>(almacenamiento.values());
    }

    @Override
    public void eliminar(String dni) {
        almacenamiento.remove(dni);
    }

    @Override
    public void actualizar(Huesped huesped) {
        if (almacenamiento.containsKey(huesped.getDni())) {
            almacenamiento.put(huesped.getDni(), huesped);
        }
    }

    public List<Huesped> buscarPorNombre(String nombre) {
        String lower = nombre.toLowerCase();
        return almacenamiento.values().stream()
                .filter(h -> h.getNombreCompleto().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public boolean existePorDni(String dni) {
        return almacenamiento.containsKey(dni);
    }
}
