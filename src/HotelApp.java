import controller.*;
import repository.*;
import service.*;
import view.*;

import javax.swing.*;
import java.awt.*;

public class HotelApp {

    /**
     * Método público que orquesta el arranque del sistema.
     */
    public void arrancar() {
        configurarTemaVisual();
        SwingUtilities.invokeLater(() -> inicializarMVC());
    }

    private void inicializarMVC() {
        // ── 1. Inicializar Repositorios (Conexión a BD) ─────────
        HabitacionRepository habRepo = new HabitacionRepository();
        HuespedRepository    hueRepo = new HuespedRepository();
        ReservaRepository    resRepo = new ReservaRepository();

        // ── 2. Inicializar Servicios (Lógica de negocio) ────────
        HabitacionService habService = new HabitacionService(habRepo);
        HuespedService    hueService = new HuespedService(hueRepo);
        ReservaService    resService = new ReservaService(resRepo, habService);

        // ── 3. Inicializar Controladores ────────────────────────
        HabitacionController habCtrl = new HabitacionController(habService);
        HuespedController    hueCtrl = new HuespedController(hueService);
        ReservaController    resCtrl = new ReservaController(resService);

        // ── 4. Configurar Ventana Principal (JFrame) ────────────
        JFrame frame = new JFrame("🏨  Hotel Grand Palace — Sistema de Gestión SOLID+MVC");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 760);
        frame.setMinimumSize(new Dimension(900, 650));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(HotelTheme.FONDO);

        // ── 5. Inicializar Vistas y Pestañas ────────────────────
        DashboardPanel  dashboard = new DashboardPanel(habCtrl, resCtrl);
        HabitacionPanel habPanel  = new HabitacionPanel(habCtrl);
        HuespedPanel    huePanel  = new HuespedPanel(hueCtrl);
        ReservaPanel    resPanel  = new ReservaPanel(resCtrl, hueCtrl, habCtrl);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(HotelTheme.FONDO);
        tabs.setForeground(HotelTheme.TEXTO);
        tabs.setFont(HotelTheme.BOLD);

        tabs.addTab("🏠 Dashboard",    dashboard);
        tabs.addTab("🛏 Habitaciones", habPanel);
        tabs.addTab("👤 Huéspedes",    huePanel);
        tabs.addTab("📋 Reservas",     resPanel);

        // Actualizar datos al cambiar de pestaña
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) {
                dashboard.actualizar();
                habPanel.actualizarTabla();
            }
            if (tabs.getSelectedIndex() == 3) resPanel.actualizarTabla();
        });

        frame.add(tabs);
        frame.setVisible(true);
    }

    private void configurarTemaVisual() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("TabbedPane.background",         HotelTheme.FONDO_PANEL);
            UIManager.put("TabbedPane.foreground",         HotelTheme.TEXTO);
            UIManager.put("TabbedPane.selected",           HotelTheme.FONDO_CARD);
            UIManager.put("TabbedPane.selectedForeground", HotelTheme.DORADO);
            UIManager.put("TabbedPane.focus",              HotelTheme.FONDO);
            UIManager.put("TabbedPane.contentAreaColor",   HotelTheme.FONDO);
            UIManager.put("OptionPane.background",         HotelTheme.FONDO_PANEL);
            UIManager.put("Panel.background",              HotelTheme.FONDO_PANEL);
            UIManager.put("OptionPane.messageForeground",  HotelTheme.TEXTO);
        } catch (Exception ignored) {}
    }
}