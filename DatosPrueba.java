package repository;

import model.Reserva;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SOLID — SRP: Solo gestiona la persistencia de reservas.
 * SOLID — OCP: Implementa interfaz; fácilmente reemplazable por BD real.
 */
public class ReservaRepository implements Repositorio<Reserva, Integer> {

    private final Map<Integer, Reserva> almacenamiento = new LinkedHashMap<>();

    @Override
    public void guardar(Reserva reserva) {
        almacenamiento.put(reserva.getId(), reserva);
    }

    @Override
    public Optional<Reserva> buscarPorId(Integer id) {
        return Optional.ofNullable(almacenamiento.get(id));
    }

    @Override
    public List<Reserva> obtenerTodos() {
        return new ArrayList<>(almacenamiento.values());
    }

    @Override
    public void eliminar(Integer id) {
        almacenamiento.remove(id);
    }

    @Override
    public void actualizar(Reserva reserva) {
        if (almacenamiento.containsKey(reserva.getId())) {
            almacenamiento.put(reserva.getId(), reserva);
        }
    }

    public List<Reserva> obtenerPorHuesped(String dni) {
        return almacenamiento.values().stream()
                .filter(r -> r.getHuesped().getDni().equals(dni))
                .collect(Collectors.toList());
    }

    public List<Reserva> obtenerActivas() {
        return almacenamiento.values().stream()
                .filter(r -> r.getEstado() == Reserva.EstadoReserva.CONFIRMADA
                          || r.getEstado() == Reserva.EstadoReserva.ACTIVA)
                .collect(Collectors.toList());
    }

    public List<Reserva> obtenerPorHabitacion(int numeroHabitacion) {
        return almacenamiento.values().stream()
                .filter(r -> r.getHabitacion().getNumero() == numeroHabitacion)
                .collect(Collectors.toList());
    }
}
