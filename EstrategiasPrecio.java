package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SOLID — SRP: Solo representa los datos de una reserva.
 * SOLID — LSP: Usa Habitacion (base) — cualquier subclase funciona.
 *
 * Ahora incorpora:
 *   · {@code tipoCliente}   → descuento según membresía del huésped.
 *   · {@code temporada}     → recargo o descuento por temporada global.
 *
 * El monto final se calcula como:
 *   precioBase × ajusteTemporada × (1 − descuentoCliente) × noches
 */
public class Reserva {

    public enum EstadoReserva {
        PENDIENTE, CONFIRMADA, ACTIVA, FINALIZADA, CANCELADA
    }

    private static final AtomicInteger contadorId = new AtomicInteger(1);

    private final int                id;
    private final Huesped            huesped;
    private final Habitacion         habitacion;
    private final LocalDate          fechaIngreso;
    private final LocalDate          fechaEgreso;
    private final int                cantidadHuespedes;
    private       EstadoReserva      estado;
    private       String             observaciones;
    private final TemporadaDescuento temporada;

    public Reserva(Huesped huesped, Habitacion habitacion,
                   LocalDate fechaIngreso, LocalDate fechaEgreso,
                   int cantidadHuespedes, String observaciones,
                   TemporadaDescuento temporada) {
        this.id                = contadorId.getAndIncrement();
        this.huesped           = huesped;
        this.habitacion        = habitacion;
        this.fechaIngreso      = fechaIngreso;
        this.fechaEgreso       = fechaEgreso;
        this.cantidadHuespedes = cantidadHuespedes;
        this.estado            = EstadoReserva.CONFIRMADA;
        this.observaciones     = observaciones;
        this.temporada         = temporada != null ? temporada : TemporadaDescuento.NINGUNA;
    }

    /** Constructor de compatibilidad sin temporada explícita. */
    public Reserva(Huesped huesped, Habitacion habitacion,
                   LocalDate fechaIngreso, LocalDate fechaEgreso,
                   int cantidadHuespedes, String observaciones) {
        this(huesped, habitacion, fechaIngreso, fechaEgreso,
             cantidadHuespedes, observaciones, TemporadaDescuento.NINGUNA);
    }

    public long getCantidadNoches() {
        return ChronoUnit.DAYS.between(fechaIngreso, fechaEgreso);
    }

    /**
     * Precio final por noche:
     *   precioBase → ajuste temporada → descuento de cliente
     */
    public double getPrecioFinalPorNoche() {
        double precio = habitacion.getPrecioPorNoche();
        precio = temporada.aplicar(precio);
        precio = huesped.getTipoCliente().aplicar(precio);
        return precio;
    }

    public double getMontoTotal() {
        return getPrecioFinalPorNoche() * getCantidadNoches();
    }

    /** Precio sin ningún descuento, solo para mostrar referencia. */
    public double getMontoSinDescuentos() {
        return habitacion.getPrecioPorNoche() * getCantidadNoches();
    }

    /** Ahorro total respecto al precio base. */
    public double getAhorro() {
        return getMontoSinDescuentos() - getMontoTotal();
    }

    // ── Getters ───────────────────────────────────────────────────

    public int              getId()               { return id; }
    public Huesped          getHuesped()          { return huesped; }
    public Habitacion       getHabitacion()       { return habitacion; }
    public LocalDate        getFechaIngreso()     { return fechaIngreso; }
    public LocalDate        getFechaEgreso()      { return fechaEgreso; }
    public int              getCantidadHuespedes(){ return cantidadHuespedes; }
    public EstadoReserva    getEstado()           { return estado; }
    public void             setEstado(EstadoReserva e) { this.estado = e; }
    public String           getObservaciones()    { return observaciones; }
    public void             setObservaciones(String o) { this.observaciones = o; }
    public TemporadaDescuento getTemporada()      { return temporada; }

    @Override
    public String toString() {
        return String.format("Reserva #%d | %s | Hab.%d | %s → %s | $%.0f | %s",
                id, huesped.getNombreCompleto(), habitacion.getNumero(),
                fechaIngreso, fechaEgreso, getMontoTotal(), estado);
    }
}
