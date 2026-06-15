package view;

import controller.HabitacionController;
import controller.ReservaController;

import javax.swing.*;
import java.awt.*;

/**
 * MVC - View: Panel de estadísticas / dashboard del hotel.
 * SOLID - SRP: Solo responsable de mostrar métricas en tiempo real.
 */
public class DashboardPanel extends JPanel {

    private final HabitacionController habCtrl;
    private final ReservaController    resCtrl;

    private JLabel lblDisponibles, lblOcupadas, lblReservasActivas, lblIngresos;
    private JProgressBar barOcupacion;

    public DashboardPanel(HabitacionController habCtrl, ReservaController resCtrl) {
        this.habCtrl = habCtrl;
        this.resCtrl = resCtrl;
        setBackground(HotelTheme.FONDO);
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        construirUI();
        actualizar();
    }

    private void construirUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HotelTheme.FONDO);

        JLabel titulo = new JLabel("🏨  Hotel Grand Palace — Dashboard");
        titulo.setFont(HotelTheme.TITULO);
        titulo.setForeground(HotelTheme.DORADO);

        JLabel subtitulo = new JLabel("Sistema de Gestión Hotelera · SOLID MVC");
        subtitulo.setFont(HotelTheme.NORMAL);
        subtitulo.setForeground(HotelTheme.TEXTO_GRIS);

        header.add(titulo,    BorderLayout.NORTH);
        header.add(subtitulo, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Cards de métricas
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(HotelTheme.FONDO);

        lblDisponibles     = new JLabel("0", SwingConstants.CENTER);
        lblOcupadas        = new JLabel("0", SwingConstants.CENTER);
        lblReservasActivas = new JLabel("0", SwingConstants.CENTER);
        lblIngresos        = new JLabel("$0", SwingConstants.CENTER);

        cards.add(crearCard("🟢 Disponibles",  lblDisponibles,  HotelTheme.VERDE));
        cards.add(crearCard("🔴 Ocupadas",      lblOcupadas,     HotelTheme.ROJO));
        cards.add(crearCard("📋 Reservas",       lblReservasActivas, HotelTheme.AZUL));
        cards.add(crearCard("💰 Ingresos Total", lblIngresos,    HotelTheme.DORADO));
        add(cards, BorderLayout.CENTER);

        // Panel inferior: barra de ocupación + SOLID info
        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 15));
        bottom.setBackground(HotelTheme.FONDO);
        bottom.add(crearBarraOcupacion());
        bottom.add(crearInfoSOLID());
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel crearCard(String titulo, JLabel valorLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(5, 5)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HotelTheme.FONDO_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(color.darker().darker());
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel titLabel = new JLabel(titulo, SwingConstants.CENTER);
        titLabel.setFont(HotelTheme.NORMAL); titLabel.setForeground(HotelTheme.TEXTO_GRIS);

        valorLabel.setFont(new Font("Serif", Font.BOLD, 38));
        valorLabel.setForeground(color);

        card.add(titLabel,   BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearBarraOcupacion() {
        JPanel p = new JPanel(new BorderLayout(10, 6));
        p.setBackground(HotelTheme.FONDO_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        JLabel lbl = new JLabel("📊  Ocupación del Hotel");
        lbl.setFont(HotelTheme.SUBTITULO); lbl.setForeground(HotelTheme.DORADO_CLARO);
        p.add(lbl, BorderLayout.NORTH);

        barOcupacion = new JProgressBar(0, 100);
        barOcupacion.setStringPainted(true);
        barOcupacion.setFont(HotelTheme.BOLD);
        barOcupacion.setForeground(HotelTheme.DORADO);
        barOcupacion.setBackground(HotelTheme.FONDO_CARD);
        barOcupacion.setPreferredSize(new Dimension(0, 28));
        p.add(barOcupacion, BorderLayout.CENTER);

        JButtonStyled btnRefresh = HotelTheme.botonSecundario("🔄 Actualizar");
        btnRefresh.addActionListener(e -> actualizar());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrap.setBackground(HotelTheme.FONDO_PANEL);
        btnWrap.add(btnRefresh);
        p.add(btnWrap, BorderLayout.SOUTH);

        return p;
    }

    private JPanel crearInfoSOLID() {
        JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
        p.setBackground(HotelTheme.FONDO);

        p.add(crearCardPrincipio("S  –  SRP",
            "Single Responsibility Principle",
            "Cada clase tiene UNA sola responsabilidad:\n" +
            "• Habitacion: datos de habitación\n" +
            "• HabitacionService: lógica de negocio\n" +
            "• HabitacionController: flujo MVC\n" +
            "• HabitacionPanel: interfaz de usuario",
            HotelTheme.VERDE));

        p.add(crearCardPrincipio("O  –  OCP",
            "Open/Closed Principle",
            "Abierto para EXTENSIÓN, cerrado para MODIFICACIÓN:\n" +
            "• Habitacion es la clase base (cerrada)\n" +
            "• HabitacionSimple, Doble, Suite, Familiar\n" +
            "  extienden SIN modificar la clase padre\n" +
            "• Agregar nuevo tipo = nueva clase, 0 cambios",
            HotelTheme.AZUL));

        p.add(crearCardPrincipio("L  –  LSP",
            "Liskov Substitution Principle",
            "Las subclases reemplazan a la clase base:\n" +
            "• Service y Controller usan Habitacion base\n" +
            "• Cualquier subtipo funciona correctamente\n" +
            "• getTipo(), getPrecio(), getCapacidad()\n" +
            "  se comportan coherentemente en cada subtipo",
            HotelTheme.NARANJA));

        return p;
    }

    private JPanel crearCardPrincipio(String titulo, String subtitulo, String detalle, Color color) {
        JPanel card = new JPanel(new BorderLayout(6, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(HotelTheme.FONDO_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(color.darker());
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel tit = new JLabel(titulo);
        tit.setFont(new Font("Serif", Font.BOLD, 20));
        tit.setForeground(color);

        JLabel sub = new JLabel(subtitulo);
        sub.setFont(HotelTheme.PEQUEÑA); sub.setForeground(HotelTheme.TEXTO_GRIS);

        JTextArea area = new JTextArea(detalle);
        area.setEditable(false); area.setOpaque(false);
        area.setForeground(HotelTheme.TEXTO); area.setFont(HotelTheme.PEQUEÑA);
        area.setLineWrap(true); area.setWrapStyleWord(true);

        JPanel top = new JPanel(new BorderLayout(3, 3));
        top.setOpaque(false);
        top.add(tit, BorderLayout.NORTH);
        top.add(sub, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    public void actualizar() {
        int disponibles = habCtrl.getDisponibles();
        int ocupadas    = habCtrl.getOcupadas();
        int total       = disponibles + ocupadas;
        int activas     = resCtrl.obtenerActivas().size();
        double ingresos = resCtrl.getIngresosTotales();

        lblDisponibles.setText(String.valueOf(disponibles));
        lblOcupadas.setText(String.valueOf(ocupadas));
        lblReservasActivas.setText(String.valueOf(activas));
        lblIngresos.setText(String.format("$%,.0f", ingresos));

        int pct = total > 0 ? (ocupadas * 100 / total) : 0;
        barOcupacion.setValue(pct);
        barOcupacion.setString(pct + "% ocupación (" + ocupadas + "/" + total + " habitaciones)");
        barOcupacion.setForeground(pct > 75 ? HotelTheme.ROJO
                                 : pct > 40 ? HotelTheme.NARANJA
                                 : HotelTheme.VERDE);
    }
}
