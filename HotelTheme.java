import controller.*;
import model.*;
import repository.*;
import service.*;
import view.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         HOTEL GRAND PALACE — Sistema de Gestión             ║
 * ║                                                              ║
 * ║  Arquitectura MVC + SOLID:                                   ║
 * ║  ► SRP — Cada clase tiene UNA responsabilidad               ║
 * ║  ► OCP — Abierto a extensión, cerrado a modificación        ║
 * ║  ► LSP — Subtipos sustituibles sin romper el sistema        ║
 * ║                                                              ║
 * ║  OCP aplicado en tres dimensiones:                           ║
 * ║  1. Jerarquía Habitacion   (herencia)                        ║
 * ║  2. EstrategiaPrecios      (Strategy Pattern)                ║
 * ║  3. TipoCliente + Temporada (enum extensibles)               ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class Main {

    public static void main(String[] args) {
        AppConfig.configurarLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            // ── Dependency Injection ──────────────────────────────
            AppContext ctx = new AppContext();

            // ── Datos de prueba ───────────────────────────────────
            DatosPrueba.cargar(ctx);

            // ── Ventana principal ─────────────────────────────────
            JFrame frame = AppConfig.crearVentana();
            frame.add(construirTabs(ctx));
            frame.setVisible(true);
        });
    }

    private static JTabbedPane construirTabs(AppContext ctx) {
        DashboardPanel  dashboard    = new DashboardPanel(ctx.habCtrl, ctx.resCtrl);
        HabitacionPanel habPanel     = new HabitacionPanel(ctx.habCtrl);
        HuespedPanel    huePanel     = new HuespedPanel(ctx.hueCtrl);
        ReservaPanel    resPanel     = new ReservaPanel(ctx.resCtrl, ctx.hueCtrl, ctx.habCtrl);
        BeneficiosPanel benPanel     = new BeneficiosPanel(ctx.hueCtrl);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(HotelTheme.FONDO);
        tabs.setForeground(HotelTheme.TEXTO);
        tabs.setFont(HotelTheme.BOLD);

        tabs.addTab("🏠 Dashboard",    dashboard);
        tabs.addTab("🛏 Habitaciones", habPanel);
        tabs.addTab("👤 Huéspedes",    huePanel);
        tabs.addTab("📋 Reservas",     resPanel);
        tabs.addTab("🎁 Beneficios",   benPanel);

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) { dashboard.actualizar(); habPanel.actualizarTabla(); }
            if (idx == 3)   resPanel.actualizarTabla();
            if (idx == 4)   benPanel.actualizarTablaClientes();
        });

        return tabs;
    }
}
