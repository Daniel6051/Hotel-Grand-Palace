package model;

/**
 * SOLID — OCP: Nueva funcionalidad sin tocar la clase base Habitacion.
 * SOLID — LSP: Sustituible por Habitacion en cualquier parte del sistema.
 */
public class HabitacionDoble extends Habitacion {

    private static final double PRECIO_BASE = 7200.0;
    private boolean conDesayuno;

    public HabitacionDoble(int numero, int piso, boolean conDesayuno) {
        super(numero, piso,
              "Habitación doble con dos camas" + (conDesayuno ? " - Desayuno incluido" : ""));
        this.conDesayuno = conDesayuno;
    }

    @Override
    public double getPrecioBase() {
        return conDesayuno ? PRECIO_BASE + 800.0 : PRECIO_BASE;
    }

    @Override
    public String getTipo() {
        return "Doble" + (conDesayuno ? " (c/Desayuno)" : "");
    }

    @Override
    public int getCapacidadMaxima() {
        return 2;
    }

    public boolean isConDesayuno() { return conDesayuno; }
}
