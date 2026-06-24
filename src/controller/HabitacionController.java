package controller;

import model.*;
import service.HabitacionService;
import java.util.List;
import java.util.Optional;

/**
 * MVC — Controller: Intermediario entre la Vista y el Servicio.
 * SOLID — SRP: Solo coordina flujo; no tiene lógica de negocio ni UI.
 * SOLID — OCP: Si se agregan nuevos tipos de habitación o nuevas
 *              estrategias de precio, este controller NO necesita cambios.
 */
public class HabitacionController {

    private final HabitacionService service;

    public HabitacionController(HabitacionService service) {
        this.service = service;
    }

    public String registrarSimple(int numero, int piso, boolean vistaMar) {
        try {
            service.registrarHabitacion(new HabitacionSimple(numero, piso, vistaMar));
            return "✅ Habitación Simple Nro." + numero + " registrada correctamente.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String registrarDoble(int numero, int piso, boolean desayuno) {
        try {
            service.registrarHabitacion(new HabitacionDoble(numero, piso, desayuno));
            return "✅ Habitación Doble Nro." + numero + " registrada correctamente.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String registrarSuite(int numero, int piso, int ambientes, boolean jacuzzi) {
        try {
            service.registrarHabitacion(new Suite(numero, piso, ambientes, jacuzzi));
            return "✅ Suite Nro." + numero + " registrada correctamente.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String registrarFamiliar(int numero, int piso, int camas, boolean litera) {
        try {
            service.registrarHabitacion(new HabitacionFamiliar(numero, piso, camas, litera));
            return "✅ Habitación Familiar Nro." + numero + " registrada correctamente.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String eliminarHabitacion(int numero) {
        try {
            service.eliminarHabitacion(numero);
            return "✅ Habitación Nro." + numero + " eliminada.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    /**
     * OCP: aplica cualquier EstrategiaPrecios sin modificar este controller.
     */
    public String aplicarEstrategia(int numero, EstrategiaPrecios estrategia) {
        try {
            return service.aplicarEstrategia(numero, estrategia);
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public List<Habitacion> obtenerTodas()        { return service.listarTodas(); }
    public List<Habitacion> obtenerDisponibles()  { return service.listarDisponibles(); }
    public Optional<Habitacion> buscarHabitacion(int numero) { return service.buscarPorNumero(numero); }

    public int    getDisponibles()           { return service.contarDisponibles(); }
    public int    getOcupadas()              { return service.contarOcupadas(); }
    public double getIngresosPotenciales()   { return service.calcularIngresosPotenciales(); }
}
