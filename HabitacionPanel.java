package view;

import controller.HabitacionController;
import controller.HuespedController;
import controller.ReservaController;
import model.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * MVC - View: Panel completo de reservas.
 * SOLID - SRP: Solo muestra y captura datos de reservas.
 * SOLID - LSP: Usa Habitacion y Huesped sin importar subclase concreta.
 */
public class ReservaPanel extends JPanel {

    private final ReservaController  reservaCtrl;
    private final HuespedController  huespedCtrl;
    private final HabitacionController habCtrl;

    private JTable tabla;
    private DefaultTableModel tableModel;

    private JTextField   txtDniHuesped, txtNumHab;
    private JTextField   txtIngreso, txtEgreso;
    private JSpinner     spnHuespedes;
    private JTextArea    txtObservaciones;
    private JTextField   txtIdAccion;
    private JLabel       lblResultado;
    private JComboBox<TemporadaDescuento> cmbTemporada;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String[] COLUMNAS = {
        "ID", "Huésped", "Membresía", "Habitación", "Tipo Hab.",
        "Ingreso", "Egreso", "Noches", "Total", "Ahorro", "Estado"
    };

    public ReservaPanel(ReservaController reservaCtrl,
                         HuespedController huespedCtrl,
                         HabitacionController habCtrl) {
        this.reservaCtrl = reservaCtrl;
        this.huespedCtrl = huespedCtrl;
        this.habCtrl     = habCtrl;
        setBackground(HotelTheme.FONDO);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        actualizarTabla();
    }

    private void construirUI() {
        JLabel titulo = new JLabel("📋  Gestión de Reservas");
        titulo.setFont(HotelTheme.TITULO);
        titulo.setForeground(HotelTheme.DORADO);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(tableModel);
        estilizarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(HotelTheme.FONDO_PANEL);
        scroll.setBorder(BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO));
        add(scroll, BorderLayout.CENTER);

        add(construirFormulario(), BorderLayout.SOUTH);
    }

    private JPanel construirFormulario() {
        JPanel wrap = new JPanel(new BorderLayout(8, 8));
        wrap.setBackground(HotelTheme.FONDO_PANEL);
        wrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel tit = new JLabel("Nueva Reserva");
        tit.setFont(HotelTheme.SUBTITULO); tit.setForeground(HotelTheme.DORADO_CLARO);
        wrap.add(tit, BorderLayout.NORTH);

        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        campos.setBackground(HotelTheme.FONDO_PANEL);

        txtDniHuesped = crearTF(10);
        txtNumHab     = crearTF(6);
        txtIngreso    = crearTF(10); txtIngreso.setText(LocalDate.now().plusDays(1).format(FMT));
        txtEgreso     = crearTF(10); txtEgreso.setText(LocalDate.now().plusDays(3).format(FMT));
        spnHuespedes  = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        estilizarSpinner(spnHuespedes);
        txtObservaciones = new JTextArea(2, 20);
        txtObservaciones.setBackground(HotelTheme.FONDO_CARD);
        txtObservaciones.setForeground(HotelTheme.TEXTO);
        txtObservaciones.setFont(HotelTheme.NORMAL);
        txtObservaciones.setCaretColor(HotelTheme.DORADO);
        txtObservaciones.setBorder(BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO));

        cmbTemporada = new JComboBox<>(TemporadaDescuento.values());
        cmbTemporada.setBackground(HotelTheme.FONDO_CARD);
        cmbTemporada.setForeground(HotelTheme.TEXTO);
        cmbTemporada.setFont(HotelTheme.NORMAL);

        campos.add(lbl("DNI Huésped:"));          campos.add(txtDniHuesped);
        campos.add(lbl("Nro. Habitación:"));       campos.add(txtNumHab);
        campos.add(lbl("Ingreso (dd/MM/yyyy):"));  campos.add(txtIngreso);
        campos.add(lbl("Egreso (dd/MM/yyyy):"));   campos.add(txtEgreso);
        campos.add(lbl("Huéspedes:"));             campos.add(spnHuespedes);
        campos.add(lbl("Temporada:"));             campos.add(cmbTemporada);
        campos.add(lbl("Observaciones:"));         campos.add(new JScrollPane(txtObservaciones));
        wrap.add(campos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botones.setBackground(HotelTheme.FONDO_PANEL);

        JButtonStyled btnCrear    = HotelTheme.botonPrimario("➕ Crear Reserva");
        JButtonStyled btnActivas  = HotelTheme.botonSecundario("📌 Ver Activas");
        JButtonStyled btnRefresh  = HotelTheme.botonSecundario("🔄 Actualizar");
        txtIdAccion               = crearTF(5);
        JButtonStyled btnActivar  = HotelTheme.botonSecundario("▶ Activar");
        JButtonStyled btnFinalizar= HotelTheme.botonSecundario("✔ Finalizar");
        JButtonStyled btnCancelar = HotelTheme.botonPeligro("✖ Cancelar");
        lblResultado              = new JLabel(" ");
        lblResultado.setFont(HotelTheme.NORMAL);

        btnCrear.addActionListener(e     -> crearReserva());
        btnActivas.addActionListener(e   -> mostrarActivas());
        btnRefresh.addActionListener(e   -> actualizarTabla());
        btnActivar.addActionListener(e   -> accionReserva("activar"));
        btnFinalizar.addActionListener(e -> accionReserva("finalizar"));
        btnCancelar.addActionListener(e  -> accionReserva("cancelar"));

        botones.add(btnCrear); botones.add(btnActivas); botones.add(btnRefresh);
        botones.add(Box.createHorizontalStrut(15));
        botones.add(lbl("ID Reserva:")); botones.add(txtIdAccion);
        botones.add(btnActivar); botones.add(btnFinalizar); botones.add(btnCancelar);
        botones.add(lblResultado);
        wrap.add(botones, BorderLayout.SOUTH);

        return wrap;
    }

    // ── Acciones ──────────────────────────────────────────────────────────────

    private void crearReserva() {
        try {
            String dni   = txtDniHuesped.getText().trim();
            int numHab   = Integer.parseInt(txtNumHab.getText().trim());
            LocalDate ingreso = LocalDate.parse(txtIngreso.getText().trim(), FMT);
            LocalDate egreso  = LocalDate.parse(txtEgreso.getText().trim(), FMT);
            int cant         = (int) spnHuespedes.getValue();
            String obs       = txtObservaciones.getText().trim();
            TemporadaDescuento temporada = (TemporadaDescuento) cmbTemporada.getSelectedItem();

            Optional<Huesped> huesped = huespedCtrl.buscarPorDni(dni);
            if (huesped.isEmpty()) { mostrar("❌ Huésped con DNI " + dni + " no encontrado."); return; }

            Optional<Habitacion> hab = habCtrl.buscarHabitacion(numHab);
            if (hab.isEmpty()) { mostrar("❌ Habitación Nro." + numHab + " no encontrada."); return; }

            String msg = reservaCtrl.crearReserva(huesped.get(), hab.get(),
                                                   ingreso, egreso, cant, obs, temporada);
            mostrar(msg);
            actualizarTabla();
            txtDniHuesped.setText(""); txtNumHab.setText(""); txtObservaciones.setText("");

        } catch (NumberFormatException ex) {
            mostrar("❌ Número de habitación inválido.");
        } catch (DateTimeParseException ex) {
            mostrar("❌ Formato de fecha inválido. Usá dd/MM/yyyy.");
        }
    }

    private void accionReserva(String accion) {
        try {
            int id = Integer.parseInt(txtIdAccion.getText().trim());
            String msg;
            switch (accion) {
                case "activar":   msg = reservaCtrl.activarReserva(id);   break;
                case "finalizar": msg = reservaCtrl.finalizarReserva(id); break;
                default:          msg = reservaCtrl.cancelarReserva(id);  break;
            }
            mostrar(msg);
            actualizarTabla();
        } catch (NumberFormatException ex) {
            mostrar("❌ Ingresá un ID válido.");
        }
    }

    private void mostrarActivas() {
        tableModel.setRowCount(0);
        List<Reserva> activas = reservaCtrl.obtenerActivas();
        for (Reserva r : activas) agregarFila(r);
        mostrar("📋 " + activas.size() + " reserva(s) activa(s).");
    }

    public void actualizarTabla() {
        tableModel.setRowCount(0);
        for (Reserva r : reservaCtrl.obtenerTodas()) agregarFila(r);
    }

    private void agregarFila(Reserva r) {
        double ahorro = r.getAhorro();
        tableModel.addRow(new Object[]{
            r.getId(),
            r.getHuesped().getNombreCompleto(),
            r.getHuesped().getTipoCliente().getIcono() + " " + r.getHuesped().getTipoCliente().getNombre(),
            "Nro." + r.getHabitacion().getNumero(),
            r.getHabitacion().getTipo(),
            r.getFechaIngreso().format(FMT),
            r.getFechaEgreso().format(FMT),
            r.getCantidadNoches() + " noches",
            String.format("$%.0f", r.getMontoTotal()),
            ahorro > 0 ? String.format("-$%.0f", ahorro) : "—",
            r.getEstado().name()
        });
    }

    private void mostrar(String msg) {
        lblResultado.setText(msg);
        lblResultado.setForeground(msg.startsWith("✅") || msg.startsWith("📋")
            ? HotelTheme.VERDE : HotelTheme.ROJO);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setForeground(HotelTheme.TEXTO_GRIS);
        l.setFont(HotelTheme.NORMAL); return l;
    }
    private JTextField crearTF(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(HotelTheme.FONDO_CARD); tf.setForeground(HotelTheme.TEXTO);
        tf.setCaretColor(HotelTheme.DORADO); tf.setFont(HotelTheme.NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return tf;
    }
    private void estilizarSpinner(JSpinner s) {
        ((JSpinner.DefaultEditor)s.getEditor()).getTextField().setBackground(HotelTheme.FONDO_CARD);
        ((JSpinner.DefaultEditor)s.getEditor()).getTextField().setForeground(HotelTheme.TEXTO);
    }
    private void estilizarTabla() {
        tabla.setBackground(HotelTheme.FONDO_PANEL); tabla.setForeground(HotelTheme.TEXTO);
        tabla.setFont(HotelTheme.NORMAL); tabla.setRowHeight(28);
        tabla.setGridColor(HotelTheme.FONDO_CARD);
        tabla.setSelectionBackground(HotelTheme.FONDO_CARD);
        tabla.setSelectionForeground(HotelTheme.DORADO);
        tabla.getTableHeader().setBackground(HotelTheme.FONDO_CARD);
        tabla.getTableHeader().setForeground(HotelTheme.DORADO);
        tabla.getTableHeader().setFont(HotelTheme.BOLD);
        tabla.setShowHorizontalLines(true); tabla.setShowVerticalLines(false);

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(sel ? HotelTheme.FONDO_CARD : HotelTheme.FONDO_PANEL);
                setForeground(HotelTheme.TEXTO); setFont(HotelTheme.NORMAL);
                // columna Estado (10)
                if (col == 10 && val != null) {
                    switch (val.toString()) {
                        case "CONFIRMADA": setForeground(HotelTheme.AZUL);      break;
                        case "ACTIVA":     setForeground(HotelTheme.VERDE);     break;
                        case "CANCELADA":  setForeground(HotelTheme.ROJO);      break;
                        case "FINALIZADA": setForeground(HotelTheme.TEXTO_GRIS);break;
                        default:           setForeground(HotelTheme.NARANJA);   break;
                    }
                    setFont(HotelTheme.BOLD);
                }
                // columna Ahorro (9)
                if (col == 9 && val != null && !val.toString().equals("—")) {
                    setForeground(HotelTheme.VERDE);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }
}
