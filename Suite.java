package model;

/**
 * SOLID — OCP: Enum que representa los distintos niveles de membresía
 * de un huésped. Cada nivel tiene un descuento asociado que se aplica
 * sobre el precio base de la habitación.
 *
 * Agregar un nuevo nivel = agregar una constante aquí. NINGUNA clase existente cambia.
 *
 * SRP: Solo define los tipos de cliente y sus beneficios.
 */
public enum TipoCliente {

    ESTANDAR("Estándar", 0.0,  "Sin descuento",           "⚪"),
    PLATA    ("Plata",   0.10, "10% de descuento",         "🥈"),
    ORO      ("Oro",     0.20, "20% de descuento + late checkout", "🥇"),
    PREMIUM  ("Premium", 0.30, "30% de descuento + desayuno incluido + upgrade de habitación", "💎");

    private final String nombre;
    private final double descuento;      // 0.10 = 10%
    private final String beneficiosDesc;
    private final String icono;

    TipoCliente(String nombre, double descuento, String beneficiosDesc, String icono) {
        this.nombre        = nombre;
        this.descuento     = descuento;
        this.beneficiosDesc = beneficiosDesc;
        this.icono         = icono;
    }

    public String getNombre()        { return nombre; }
    public double getDescuento()     { return descuento; }
    public String getBeneficios()    { return beneficiosDesc; }
    public String getIcono()         { return icono; }

    /** Aplica el descuento del tipo de cliente sobre un precio dado. */
    public double aplicar(double precio) {
        return precio * (1.0 - descuento);
    }

    @Override
    public String toString() {
        return icono + " " + nombre;
    }
}
