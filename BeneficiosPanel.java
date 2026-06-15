package service;

import model.EstrategiaPrecios;
import model.Habitacion;
import repository.HabitacionRepository;
import java.util.List;
import java.util.Optional;

/**
 * SOLID — SRP: Solo lógica de negocio relacionada con habitaciones.
 *              No maneja UI ni persistencia directa.
 * SOLID — OCP: Depende de la abstracción HabitacionRepository,
 *              no de una implementación concreta.
 *              Permite aplicar EstrategiaPrecios sobre cualquier habitación
 *              sin modificar ni la habitación ni sus subclases.
 */
public class HabitacionService {

    private final HabitacionRepository repository;

    public HabitacionService(HabitacionRepository repository) {
        this.repository = repository;
    }

    public void registrarHabitacion(Habitacion habitacion) {
        if (repository.buscarPorId(habitacion.getNumero()).isPresent()) {
            throw new IllegalArgumentException(
                "Ya existe una habitación con el número " + habitacion.getNumero());
        }
        repository.guardar(habitacion);
    }

    public void eliminarHabitacion(int numero) {
        if (repository.buscarPorId(numero).isEmpty()) {
            throw new IllegalArgumentException(
                "No existe habitación con número " + numero);
        }
        repository.eliminar(numero);
    }

    /**
     * OCP: aplica una estrategia de precios a una habitación.
     * Se puede agregar cualquier nueva EstrategiaPrecios sin cambiar este método.
     */
    public String aplicarEstrategia(int numero, EstrategiaPrecios estrategia) {
        Habitacion hab = repository.buscarPorId(numero)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No existe habitación con número " + numero));
        hab.setEstrategiaPrecios(estrategia);
        repository.actualizar(hab);
        return String.format("Estrategia '%s' aplicada a Hab.%d. Nuevo precio: $%.0f/noche",
                estrategia.getDescripcion(), numero, hab.getPrecioPorNoche());
    }

    public List<Habitacion> listarTodas() {
        return repository.obtenerTodos();
    }

    public List<Habitacion> listarDisponibles() {
        return repository.obtenerDisponibles();
    }

    public Optional<Habitacion> buscarPorNumero(int numero) {
        return repository.buscarPorId(numero);
    }

    public void marcarOcupada(int numero) {
        repository.buscarPorId(numero).ifPresent(h -> {
            h.setOcupada(true);
            repository.actualizar(h);
        });
    }

    public void marcarDisponible(int numero) {
        repository.buscarPorId(numero).ifPresent(h -> {
            h.setOcupada(false);
            repository.actualizar(h);
        });
    }

    public int contarDisponibles() {
        return repository.obtenerDisponibles().size();
    }

    public int contarOcupadas() {
        return (int)(repository.obtenerTodos().size() - contarDisponibles());
    }

    public double calcularIngresosPotenciales() {
        return repository.obtenerDisponibles().stream()
                .mapToDouble(Habitacion::getPrecioPorNoche)
                .sum();
    }
}
