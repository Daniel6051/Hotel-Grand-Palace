package controller;

import model.*;
import service.ReservaService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * MVC — Controller: Puente entre vista y servicio de reservas.
 * SOLID — SRP: Solo orquesta; delega validación y lógica al servicio.
 * SOLID — LSP: Trabaja con Habitacion (base) — cualquier subtipo es válido.
 */
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    public String crearReserva(Huesped huesped, Habitacion habitacion,
                                LocalDate ingreso, LocalDate egreso,
                                int cantHuespedes, String observaciones) {
        try {
            Reserva r = service.crearReserva(huesped, habitacion,
                                              ingreso, egreso, cantHuespedes, observaciones);
            return String.format("✅ Reserva #%d creada. Total: $%.0f", r.getId(), r.getMontoTotal());
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String cancelarReserva(int id) {
        try {
            service.cancelarReserva(id);
            return "✅ Reserva #" + id + " cancelada correctamente.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String finalizarReserva(int id) {
        try {
            service.finalizarReserva(id);
            return "✅ Reserva #" + id + " finalizada. Habitación liberada.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String activarReserva(int id) {
        try {
            service.activarReserva(id);
            return "✅ Reserva #" + id + " marcada como ACTIVA (huésped en hotel).";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public List<Reserva>     obtenerTodas()              { return service.listarTodas(); }
    public List<Reserva>     obtenerActivas()             { return service.listarActivas(); }
    public List<Reserva>     obtenerPorHuesped(String d)  { return service.listarPorHuesped(d); }
    public Optional<Reserva> buscarPorId(int id)          { return service.buscarPorId(id); }
    public double            getIngresosTotales()         { return service.calcularIngresosTotales(); }
}
