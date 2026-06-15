package model;

/**
 * SOLID — OCP: Enum que representa las temporadas del año con su
 * descuento o recargo global aplicable a CUALQUIER tipo de huésped.
 *
 * Se combina con el descuento de TipoCliente de forma multiplicativa:
 *   precioFinal = precioBase × (1 - descuentoTemporada) × (1 - descuentoCliente)
 *
 * SRP: Solo define las temporadas y sus factores de ajuste.
 */
public enum TemporadaDescuento {

    NINGUNA  ("Sin temporada especial", 0.0,   false, "📅"),
    VERANO   ("Temporada de Verano",    0.15,  false, "☀️"),   // 15% recargo
    INVIERNO ("Temporada de Invierno",  0.10,  true,  "❄️"),   // 10% descuento
    SEMANA_SANTA("Semana Santa",        0.20,  false, "✝️"),   // 20% recargo
    FIN_DE_ANIO ("Fin de Año",          0.25,  false, "🎆");   // 25% recargo

    private final String descripcion;
    private final double porcentaje;   // valor absoluto del ajuste
    private final boolean esDescuento; // true = descuento, false = recargo
    private final String icono;

    TemporadaDescuento(String descripcion, double porcentaje, boolean esDescuento, String icono) {
        this.descripcion  = descripcion;
        this.porcentaje   = porcentaje;
        this.esDescuento  = esDescuento;
        this.icono        = icono;
    }

    public String getDescripcion() { return descripcion; }
    public String getIcono()       { return icono; }
    public boolean esDescuento()   { return esDescuento; }

    /** Texto legible: "+15% recargo" o "-10% descuento". */
    public String getEtiqueta() {
        if (porcentaje == 0.0) return "Sin ajuste";
        return (esDescuento ? "-" : "+") + String.format("%.0f%%", porcentaje * 100)
               + (esDescuento ? " descuento" : " recargo");
    }

    /**
     * Aplica el ajuste de temporada sobre un precio.
     * Recargo → precio × (1 + porcentaje)
     * Descuento → precio × (1 - porcentaje)
     */
    public double aplicar(double precio) {
        if (esDescuento) return precio * (1.0 - porcentaje);
        return precio * (1.0 + porcentaje);
    }

    @Override
    public String toString() {
        return icono + " " + descripcion;
    }
}
