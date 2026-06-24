package controller;

import model.Huesped;
import model.NivelHuesped;
import service.HuespedService;
import java.util.List;
import java.util.Optional;

public class HuespedController {

    private final HuespedService service;

    public HuespedController(HuespedService service) {
        this.service = service;
    }

    // Actualizamos la firma para recibir el nivel
    public String registrarHuesped(String dni, String nombre, String apellido,
                                    String email, String telefono, String nacionalidad, NivelHuesped nivel) {
        try {
            Huesped h = new Huesped(dni, nombre, apellido, email, telefono, nacionalidad, nivel);
            service.registrarHuesped(h);
            return "✅ Huésped " + nombre + " " + apellido + " registrado como " + nivel + ".";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public String eliminarHuesped(String dni) {
        try {
            service.eliminarHuesped(dni);
            return "✅ Huésped con DNI " + dni + " eliminado.";
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }

    public List<Huesped>        obtenerTodos()            { return service.listarTodos(); }
    public Optional<Huesped>    buscarPorDni(String dni)  { return service.buscarPorDni(dni); }
    public List<Huesped>        buscarPorNombre(String n) { return service.buscarPorNombre(n); }
}