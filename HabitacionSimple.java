package model;

/**
 * SOLID — SRP: Esta clase SOLO representa los datos de una habitación.
 *              No calcula UI ni maneja persistencia.
 *
 * SOLID — OCP (aplicación mejorada):
 *   La clase es CERRADA para modificación (atributos base no cambian).
 *   Es ABIERTA para extensión de dos formas:
 *     1. Por herencia: nuevos tipos de habitación (HabitacionSimple, Suite, etc.)
 *        se agregan sin modificar esta clase.
 *     2. Por composición: la lógica de precios se delega a EstrategiaPrecios,
 *        permitiendo cambiar políticas de precio (temporada, descuento, corporativo)
 *        sin modificar ni esta clase ni sus subclases.
 */
public abstract class Habitacion {

    private int numero;
    private int piso;
    private boolean ocupada;
    private String descripcion;

    // OCP por composición: estrategia de precios intercambiable sin modificar subclases
    private EstrategiaPrecios estrategiaPrecios;

    public Habitacion(int numero, int piso, String descripcion) {
        this.numero = numero;
        this.piso = piso;
        this.ocupada = false;
        this.descripcion = descripcion;
        this.estrategiaPrecios = new EstrategiasPrecio.Estandar(); // defecto
    }

    // ── Métodos abstractos: cada subclase define su tipo y atributos propios ──

    /** Precio base propio del tipo de habitación (sin estrategia aplicada) */
    public abstract double getPrecioBase();

    public abstract String getTipo();

    public abstract int getCapacidadMaxima();

    // ── Precio final: delega en la estrategia inyectada ──────────────────────

    /**
     * OCP: el precio final = precioBase × estrategia.
     * Agregar una nueva política de precios no modifica esta clase ni las subclases.
     */
    public double getPrecioPorNoche() {
        return estrategiaPrecios.calcular(getPrecioBase());
    }

    public void setEstrategiaPrecios(EstrategiaPrecios estrategia) {
        if (estrategia == null) throw new IllegalArgumentException("La estrategia no puede ser nula.");
        this.estrategiaPrecios = estrategia;
    }

    public EstrategiaPrecios getEstrategiaPrecios() {
        return estrategiaPrecios;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int getNumero() { return numero; }
    public int getPiso() { return piso; }
    public boolean isOcupada() { return ocupada; }
    public void setOcupada(boolean ocupada) { this.ocupada = ocupada; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getEstado() {
        return ocupada ? "Ocupada" : "Disponible";
    }

    @Override
    public String toString() {
        return String.format("Hab %d | %s | Piso %d | $%.0f/noche [%s] | %s",
                numero, getTipo(), piso, getPrecioPorNoche(),
                estrategiaPrecios.getDescripcion(), getEstado());
    }
}
