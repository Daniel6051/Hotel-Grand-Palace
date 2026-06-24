package model;

/**
 * OCP — Implementaciones concretas de EstrategiaPrecios.
 *
 * Cada clase implementa una política distinta de precios.
 * Agregar una nueva política = nueva clase aquí. NINGUNA clase existente cambia.
 *
 * Ejemplos aplicables al rubro hotelería:
 *   PrecioEstandar     → precio base sin modificaciones
 *   PrecioTemporadaAlta → recargo del 40% en feriados / verano
 *   PrecioDescuento    → descuento por estadías largas o clientes frecuentes
 *   PrecioCorporativo  → tarifa especial para empresas convenidas
 */
public class EstrategiasPrecio {

    /** Precio sin ningún ajuste. Caso por defecto. */
    public static class Estandar implements EstrategiaPrecios {
        @Override
        public double calcular(double precioBase) {
            return precioBase;
        }
        @Override
        public String getDescripcion() { return "Tarifa estándar"; }
    }

    /** Temporada alta: recargo del 40% sobre el precio base. */
    public static class TemporadaAlta implements EstrategiaPrecios {
        private static final double RECARGO = 1.40;
        @Override
        public double calcular(double precioBase) {
            return precioBase * RECARGO;
        }
        @Override
        public String getDescripcion() { return "Temporada alta (+40%)"; }
    }

    /** Descuento por estadía larga o cliente frecuente. */
    public static class Descuento implements EstrategiaPrecios {
        private final double porcentajeDescuento; // ej: 0.15 = 15%

        public Descuento(double porcentajeDescuento) {
            this.porcentajeDescuento = porcentajeDescuento;
        }

        @Override
        public double calcular(double precioBase) {
            return precioBase * (1.0 - porcentajeDescuento);
        }

        @Override
        public String getDescripcion() {
            return String.format("Descuento %.0f%%", porcentajeDescuento * 100);
        }
    }

    /** Tarifa corporativa fija, independiente del precio base. */
    public static class Corporativa implements EstrategiaPrecios {
        private final double tarifaFija;

        public Corporativa(double tarifaFija) {
            this.tarifaFija = tarifaFija;
        }

        @Override
        public double calcular(double precioBase) {
            return tarifaFija;
        }

        @Override
        public String getDescripcion() {
            return String.format("Tarifa corporativa $%.0f", tarifaFija);
        }
    }
}
