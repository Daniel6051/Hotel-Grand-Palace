package model;

/**
 * SOLID — OCP: Nueva categoría de habitación agregada sin modificar nada existente.
 * SOLID — LSP: Sustituible por Habitacion — ningún contrato roto.
 */
public class HabitacionFamiliar extends Habitacion {

    private static final double PRECIO_BASE = 10500.0;
    private int cantidadCamas;
    private boolean conLitera;

    public HabitacionFamiliar(int numero, int piso, int cantidadCamas, boolean conLitera) {
        super(numero, piso,
              String.format("Habitación familiar con %d camas%s",
                            cantidadCamas, conLitera ? " y litera" : ""));
        this.cantidadCamas = cantidadCamas;
        this.conLitera = conLitera;
    }

    @Override
    public double getPrecioBase() {
        double precio = PRECIO_BASE + (cantidadCamas - 2) * 1500.0;
        if (conLitera) precio += 1000.0;
        return precio;
    }

    @Override
    public String getTipo() {
        return "Familiar " + cantidadCamas + " camas" + (conLitera ? " + Litera" : "");
    }

    @Override
    public int getCapacidadMaxima() {
        return cantidadCamas + (conLitera ? 2 : 0);
    }

    public int getCantidadCamas() { return cantidadCamas; }
    public boolean isConLitera() { return conLitera; }
}
