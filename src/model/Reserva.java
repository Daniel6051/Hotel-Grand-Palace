package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reserva {

    public enum EstadoReserva {
        PENDIENTE, CONFIRMADA, ACTIVA, FINALIZADA, CANCELADA
    }

    private int id;
    private final Huesped huesped;
    private final Habitacion habitacion;
    private final LocalDate fechaIngreso;
    private final LocalDate fechaEgreso;
    private final int cantidadHuespedes;
    private EstadoReserva estado;
    private String observaciones;

    public Reserva(Huesped huesped, Habitacion habitacion,
                   LocalDate fechaIngreso, LocalDate fechaEgreso,
                   int cantidadHuespedes, String observaciones) {
        this.huesped = huesped;
        this.habitacion = habitacion;
        this.fechaIngreso = fechaIngreso;
        this.fechaEgreso = fechaEgreso;
        this.cantidadHuespedes = cantidadHuespedes;
        this.estado = EstadoReserva.CONFIRMADA;
        this.observaciones = observaciones;
    }

    public long getCantidadNoches() {
        return ChronoUnit.DAYS.between(fechaIngreso, fechaEgreso);
    }

    // ¡Acá ocurre la magia del descuento!
    public double getMontoTotal() {
        double subtotal = habitacion.getPrecioPorNoche() * getCantidadNoches();
        return subtotal * (1.0 - huesped.getNivel().getDescuento());
    }

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }
    public Huesped getHuesped()           { return huesped; }
    public Habitacion getHabitacion()     { return habitacion; }
    public LocalDate getFechaIngreso()    { return fechaIngreso; }
    public LocalDate getFechaEgreso()     { return fechaEgreso; }
    public int getCantidadHuespedes()     { return cantidadHuespedes; }
    public EstadoReserva getEstado()      { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
    public String getObservaciones()      { return observaciones; }
    public void setObservaciones(String o){ this.observaciones = o; }

    @Override
    public String toString() {
        return String.format("Reserva #%d | %s | Hab.%d | %s → %s | $%.0f | %s",
                id, huesped.getNombreCompleto(), habitacion.getNumero(),
                fechaIngreso, fechaEgreso, getMontoTotal(), estado);
    }
}