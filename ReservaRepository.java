package model;

/**
 * SOLID — OCP: Extensión para suites de lujo sin modificar Habitacion.
 * SOLID — LSP: Compatible con toda lógica que usa Habitacion base.
 */
public class Suite extends Habitacion {

    private static final double PRECIO_BASE = 18000.0;
    private int cantidadAmbientes;
    private boolean conJacuzzi;

    public Suite(int numero, int piso, int cantidadAmbientes, boolean conJacuzzi) {
        super(numero, piso,
              String.format("Suite de %d ambientes%s", cantidadAmbientes,
                            conJacuzzi ? " con Jacuzzi" : ""));
        this.cantidadAmbientes = cantidadAmbientes;
        this.conJacuzzi = conJacuzzi;
    }

    @Override
    public double getPrecioBase() {
        double precio = PRECIO_BASE * cantidadAmbientes;
        if (conJacuzzi) precio += 5000.0;
        return precio;
    }

    @Override
    public String getTipo() {
        return "Suite " + cantidadAmbientes + " amb." + (conJacuzzi ? " + Jacuzzi" : "");
    }

    @Override
    public int getCapacidadMaxima() {
        return cantidadAmbientes * 2;
    }

    public boolean isConJacuzzi() { return conJacuzzi; }
    public int getCantidadAmbientes() { return cantidadAmbientes; }
}
