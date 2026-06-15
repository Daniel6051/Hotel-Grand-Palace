package model;

/**
 * OCP — Open/Closed Principle (mejora principal):
 *
 * Esta interfaz encapsula la lógica de cálculo de precios como
 * una ESTRATEGIA intercambiable. Permite agregar nuevas políticas
 * de precios (temporada alta, descuentos, tarifas corporativas)
 * SIN modificar ninguna subclase de Habitacion existente.
 *
 * Antes: el precio estaba hardcodeado en cada subclase (viola OCP
 * cuando el negocio necesita variaciones de precio).
 * Ahora: se inyecta la estrategia → abierto a extensión, cerrado a modificación.
 */
public interface EstrategiaPrecios {

    /**
     * Calcula el precio final a partir del precio base de la habitación.
     * @param precioBase precio base definido por el tipo de habitación
     * @return precio final a cobrar por noche
     */
    double calcular(double precioBase);

    /** Descripción legible de la estrategia aplicada */
    String getDescripcion();
}
