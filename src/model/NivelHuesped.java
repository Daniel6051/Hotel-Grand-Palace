package model;

public enum NivelHuesped {
    BRONCE(0.0),   // 0% descuento
    PLATA(0.05),   // 5% descuento
    ORO(0.10),     // 10% descuento
    PLATINO(0.15); // 15% descuento

    private final double descuento;

    NivelHuesped(double descuento) {
        this.descuento = descuento;
    }

    public double getDescuento() {
        return descuento;
    }
}