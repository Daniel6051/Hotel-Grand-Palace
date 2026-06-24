package model;

/**
 * SOLID — OCP: Extensión de Habitacion sin modificar la clase base.
 * SOLID — LSP: Puede reemplazar a Habitacion en cualquier contexto
 *              sin romper el comportamiento esperado del sistema.
 */
public class HabitacionSimple extends Habitacion {

    private static final double PRECIO_BASE = 4500.0;
    private boolean tieneVistaMar;

    public HabitacionSimple(int numero, int piso, boolean tieneVistaMar) {
        super(numero, piso,
              "Habitación individual con cama simple" + (tieneVistaMar ? " y vista al mar" : ""));
        this.tieneVistaMar = tieneVistaMar;
    }

    /**
     * OCP: el recargo por vista al mar es lógica propia de este tipo.
     * La estrategia de precio (temporada, descuento, etc.) se aplica ENCIMA
     * de este precioBase en la clase padre, sin modificar este método.
     */
    @Override
    public double getPrecioBase() {
        return tieneVistaMar ? PRECIO_BASE * 1.20 : PRECIO_BASE;
    }

    @Override
    public String getTipo() {
        return "Simple" + (tieneVistaMar ? " (Vista Mar)" : "");
    }

    @Override
    public int getCapacidadMaxima() {
        return 1;
    }

    public boolean isTieneVistaMar() { return tieneVistaMar; }
}
