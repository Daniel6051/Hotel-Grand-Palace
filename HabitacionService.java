import model.*;
import java.time.LocalDate;

/**
 * SRP — Carga de datos de prueba aislada del Main.
 *
 * Demuestra OCP en tres dimensiones:
 *   1. Herencia de Habitacion (4 subtipos)
 *   2. EstrategiaPrecios (composición, Strategy Pattern)
 *   3. TipoCliente y TemporadaDescuento (enums extensibles)
 */
public class DatosPrueba {

    private DatosPrueba() {}

    public static void cargar(AppContext ctx) {
        cargarHabitaciones(ctx);
        cargarHuespedes(ctx);
        cargarReservas(ctx);
    }

    // ── OCP Dimensión 1: Herencia ─────────────────────────────────────────────

    private static void cargarHabitaciones(AppContext ctx) {
        ctx.habCtrl.registrarSimple(101, 1, false);
        ctx.habCtrl.registrarSimple(102, 1, true);
        ctx.habCtrl.registrarSimple(103, 1, false);
        ctx.habCtrl.registrarDoble(201, 2, false);
        ctx.habCtrl.registrarDoble(202, 2, true);
        ctx.habCtrl.registrarDoble(203, 2, false);
        ctx.habCtrl.registrarFamiliar(301, 3, 3, true);
        ctx.habCtrl.registrarFamiliar(302, 3, 4, false);
        ctx.habCtrl.registrarSuite(401, 4, 2, false);
        ctx.habCtrl.registrarSuite(501, 5, 3, true);
        ctx.habCtrl.registrarSuite(502, 5, 2, true);

        // OCP Dimensión 2: Composición (EstrategiaPrecios)
        ctx.habCtrl.aplicarEstrategia(501, new EstrategiasPrecio.TemporadaAlta());
        ctx.habCtrl.aplicarEstrategia(502, new EstrategiasPrecio.Corporativa(22000.0));
        ctx.habCtrl.aplicarEstrategia(302, new EstrategiasPrecio.Descuento(0.15));
    }

    // ── OCP Dimensión 3: TipoCliente extensible ───────────────────────────────

    private static void cargarHuespedes(AppContext ctx) {
        ctx.hueCtrl.registrarHuesped("28451236", "Carlos",  "Rodríguez", "carlos@mail.com",
                                     "2615001234", "Argentina", TipoCliente.ORO);
        ctx.hueCtrl.registrarHuesped("35782091", "María",   "González",  "maria@mail.com",
                                     "2615005678", "Argentina", TipoCliente.PLATA);
        ctx.hueCtrl.registrarHuesped("42301567", "John",    "Smith",     "john@mail.com",
                                     "2615009012", "USA",       TipoCliente.PREMIUM);
        ctx.hueCtrl.registrarHuesped("19876543", "Ana",     "López",     "ana@mail.com",
                                     "2615003456", "Chile",     TipoCliente.ESTANDAR);
        ctx.hueCtrl.registrarHuesped("31245789", "Roberto", "Fernández", "roberto@mail.com",
                                     "2615007890", "Brasil",    TipoCliente.PLATA);
        ctx.hueCtrl.registrarHuesped("25987654", "Lucía",   "Martínez",  "lucia@mail.com",
                                     "2615002345", "Argentina", TipoCliente.ORO);
    }

    // ── LSP en acción: distintos subtipos de Habitacion con distintas temporadas ─

    private static void cargarReservas(AppContext ctx) {
        // Carlos (Oro) en temporada Verano — descuento cliente + recargo temporada
        ctx.habCtrl.buscarHabitacion(201).ifPresent(hab ->
            ctx.hueCtrl.buscarPorDni("28451236").ifPresent(h ->
                ctx.resCtrl.crearReserva(h, hab,
                    LocalDate.now().plusDays(2), LocalDate.now().plusDays(5),
                    2, "Aniversario - agregar flores", TemporadaDescuento.VERANO)));

        // John (Premium) en temporada Fin de Año — mayor recargo, mayor descuento
        ctx.habCtrl.buscarHabitacion(401).ifPresent(hab ->
            ctx.hueCtrl.buscarPorDni("42301567").ifPresent(h ->
                ctx.resCtrl.crearReserva(h, hab,
                    LocalDate.now().plusDays(1), LocalDate.now().plusDays(4),
                    2, "Cliente VIP - servicio premium", TemporadaDescuento.FIN_DE_ANIO)));

        // María (Plata) sin temporada especial
        ctx.habCtrl.buscarHabitacion(301).ifPresent(hab ->
            ctx.hueCtrl.buscarPorDni("35782091").ifPresent(h ->
                ctx.resCtrl.crearReserva(h, hab,
                    LocalDate.now().plusDays(3), LocalDate.now().plusDays(8),
                    4, "Vacaciones familiares", TemporadaDescuento.NINGUNA)));

        ctx.resCtrl.activarReserva(2);
    }
}
