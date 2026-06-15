package service;

import model.*;
import repository.ReservaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * SOLID — SRP: Lógica de negocio de reservas únicamente.
 * SOLID — OCP: Puede extenderse sin modificar esta clase.
 * SOLID — LSP: Trabaja con Habitacion base — acepta cualquier subtipo.
 */
public class ReservaService {

    private final ReservaRepository repository;
    private final HabitacionService  habitacionService;

    public ReservaService(ReservaRepository repository, HabitacionService habitacionService) {
        this.repository       = repository;
        this.habitacionService = habitacionService;
    }

    /** Crea una reserva aplicando temporada y tipo de cliente al precio. */
    public Reserva crearReserva(Huesped huesped, Habitacion habitacion,
                                LocalDate ingreso, LocalDate egreso,
                                int cantHuespedes, String observaciones,
                                TemporadaDescuento temporada) {
        validarFechas(ingreso, egreso);
        validarCapacidad(habitacion, cantHuespedes);
        validarDisponibilidad(habitacion);

        Reserva reserva = new Reserva(huesped, habitacion, ingreso, egreso,
                                      cantHuespedes, observaciones, temporada);
        repository.guardar(reserva);
        habitacionService.marcarOcupada(habitacion.getNumero());
        return reserva;
    }

    /** Compatibilidad sin temporada. */
    public Reserva crearReserva(Huesped huesped, Habitacion habitacion,
                                LocalDate ingreso, LocalDate egreso,
                                int cantHuespedes, String observaciones) {
        return crearReserva(huesped, habitacion, ingreso, egreso,
                            cantHuespedes, observaciones, TemporadaDescuento.NINGUNA);
    }

    public void cancelarReserva(int idReserva) {
        Reserva reserva = repository.buscarPorId(idReserva)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No existe reserva con ID " + idReserva));
        if (reserva.getEstado() == Reserva.EstadoReserva.CANCELADA)
            throw new IllegalStateException("La reserva ya está cancelada.");
        if (reserva.getEstado() == Reserva.EstadoReserva.FINALIZADA)
            throw new IllegalStateException("No se puede cancelar una reserva finalizada.");
        reserva.setEstado(Reserva.EstadoReserva.CANCELADA);
        repository.actualizar(reserva);
        habitacionService.marcarDisponible(reserva.getHabitacion().getNumero());
    }

    public void finalizarReserva(int idReserva) {
        Reserva reserva = repository.buscarPorId(idReserva)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No existe reserva con ID " + idReserva));
        if (reserva.getEstado() == Reserva.EstadoReserva.CANCELADA)
            throw new IllegalStateException("No se puede finalizar una reserva cancelada.");
        reserva.setEstado(Reserva.EstadoReserva.FINALIZADA);
        repository.actualizar(reserva);
        habitacionService.marcarDisponible(reserva.getHabitacion().getNumero());
    }

    public void activarReserva(int idReserva) {
        Reserva reserva = repository.buscarPorId(idReserva)
                .orElseThrow(() -> new IllegalArgumentException(
                    "No existe reserva con ID " + idReserva));
        if (reserva.getEstado() != Reserva.EstadoReserva.CONFIRMADA)
            throw new IllegalStateException("Solo se pueden activar reservas CONFIRMADAS.");
        reserva.setEstado(Reserva.EstadoReserva.ACTIVA);
        repository.actualizar(reserva);
    }

    public List<Reserva>     listarTodas()              { return repository.obtenerTodos(); }
    public List<Reserva>     listarActivas()            { return repository.obtenerActivas(); }
    public List<Reserva>     listarPorHuesped(String d) { return repository.obtenerPorHuesped(d); }
    public Optional<Reserva> buscarPorId(int id)        { return repository.buscarPorId(id); }

    public double calcularIngresosTotales() {
        return repository.obtenerTodos().stream()
                .filter(r -> r.getEstado() != Reserva.EstadoReserva.CANCELADA)
                .mapToDouble(Reserva::getMontoTotal)
                .sum();
    }

    // ── Validaciones privadas ──────────────────────────────────────────────────

    private void validarFechas(LocalDate ingreso, LocalDate egreso) {
        if (ingreso == null || egreso == null)
            throw new IllegalArgumentException("Las fechas no pueden ser nulas.");
        if (!ingreso.isBefore(egreso))
            throw new IllegalArgumentException(
                "La fecha de ingreso debe ser anterior a la de egreso.");
        if (ingreso.isBefore(LocalDate.now()))
            throw new IllegalArgumentException(
                "La fecha de ingreso no puede ser anterior a hoy.");
    }

    private void validarCapacidad(Habitacion habitacion, int cantHuespedes) {
        if (cantHuespedes < 1)
            throw new IllegalArgumentException("Debe haber al menos 1 huésped.");
        if (cantHuespedes > habitacion.getCapacidadMaxima())
            throw new IllegalArgumentException(
                String.format("La habitación %s admite máximo %d huéspedes.",
                    habitacion.getTipo(), habitacion.getCapacidadMaxima()));
    }

    private void validarDisponibilidad(Habitacion habitacion) {
        if (habitacion.isOcupada())
            throw new IllegalStateException(
                "La habitación " + habitacion.getNumero() + " ya está ocupada.");
    }
}
