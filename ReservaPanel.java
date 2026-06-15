package service;

import model.Huesped;
import repository.HuespedRepository;
import java.util.List;
import java.util.Optional;

/**
 * SOLID — SRP: Lógica de negocio exclusiva de huéspedes.
 * SOLID — OCP: Depende de la abstracción del repositorio.
 */
public class HuespedService {

    private final HuespedRepository repository;

    public HuespedService(HuespedRepository repository) {
        this.repository = repository;
    }

    public void registrarHuesped(Huesped huesped) {
        if (repository.existePorDni(huesped.getDni())) {
            throw new IllegalArgumentException(
                "Ya existe un huésped con DNI " + huesped.getDni());
        }
        validarDni(huesped.getDni());
        validarEmail(huesped.getEmail());
        repository.guardar(huesped);
    }

    public void actualizarHuesped(Huesped huesped) {
        if (!repository.existePorDni(huesped.getDni())) {
            throw new IllegalArgumentException(
                "No existe huésped con DNI " + huesped.getDni());
        }
        repository.actualizar(huesped);
    }

    public void eliminarHuesped(String dni) {
        if (repository.buscarPorId(dni).isEmpty()) {
            throw new IllegalArgumentException("No existe huésped con DNI " + dni);
        }
        repository.eliminar(dni);
    }

    public List<Huesped> listarTodos() {
        return repository.obtenerTodos();
    }

    public Optional<Huesped> buscarPorDni(String dni) {
        return repository.buscarPorId(dni);
    }

    public List<Huesped> buscarPorNombre(String nombre) {
        return repository.buscarPorNombre(nombre);
    }

    // ── Validaciones privadas ─────────────────────────────────────────────────

    private void validarDni(String dni) {
        if (dni == null || dni.trim().isEmpty() || dni.length() < 7) {
            throw new IllegalArgumentException("DNI inválido: debe tener al menos 7 dígitos.");
        }
    }

    private void validarEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email inválido: " + email);
        }
    }
}
