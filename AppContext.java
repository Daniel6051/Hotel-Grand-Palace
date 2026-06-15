package view;

import controller.HuespedController;
import model.Huesped;
import model.TipoCliente;
import model.TemporadaDescuento;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * MVC — View: Panel de gestión de beneficios por membresía y temporadas.
 * SOLID — SRP: Solo muestra y permite modificar tipos de cliente y temporadas.
 */
public class BeneficiosPanel extends JPanel {

    private final HuespedController huespedCtrl;

    private JTable tablaClientes;
    private DefaultTableModel modeloClientes;

    private JTable tablaTemporadas;
    private DefaultTableModel modeloTemporadas;

    private JTextField txtDniBuscar;
    private JComboBox<TipoCliente>      cmbTipoCliente;
    private JComboBox<TemporadaDescuento> cmbTemporadaSimulacion;
    private JTextField txtPrecioBase;
    private JLabel lblResultadoSimulacion;
    private JLabel lblResultadoAccion;

    private static final String[] COLS_CLIENTES = {
        "DNI", "Nombre Completo", "Membresía", "Descuento", "Beneficios"
    };
    private static final String[] COLS_TEMPORADAS = {
        "Temporada", "Tipo", "Ajuste", "Descripción"
    };

    public BeneficiosPanel(HuespedController huespedCtrl) {
        this.huespedCtrl = huespedCtrl;
        setBackground(HotelTheme.FONDO);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        actualizarTablaClientes();
        cargarTemporadas();
    }

    private void construirUI() {
        // ── Título ──────────────────────────────────────────────────────
        JLabel titulo = new JLabel("🎁  Beneficios y Membresías");
        titulo.setFont(HotelTheme.TITULO);
        titulo.setForeground(HotelTheme.DORADO);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        // ── Centro: split vertical ──────────────────────────────────────
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                                          panelClientes(), panelInferior());
        split.setResizeWeight(0.55);
        split.setDividerSize(6);
        split.setBackground(HotelTheme.FONDO);
        add(split, BorderLayout.CENTER);
    }

    // ── Panel superior: tabla de clientes ──────────────────────────────

    private JPanel panelClientes() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(HotelTheme.FONDO);

        JLabel sub = new JLabel("👥  Membresías de Huéspedes");
        sub.setFont(HotelTheme.SUBTITULO);
        sub.setForeground(HotelTheme.DORADO_CLARO);
        p.add(sub, BorderLayout.NORTH);

        modeloClientes = new DefaultTableModel(COLS_CLIENTES, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaClientes = new JTable(modeloClientes);
        estilizarTabla(tablaClientes);
        tablaClientes.getColumnModel().getColumn(4).setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(tablaClientes);
        scroll.getViewport().setBackground(HotelTheme.FONDO_PANEL);
        scroll.setBorder(BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO));
        p.add(scroll, BorderLayout.CENTER);

        p.add(panelCambioMembresia(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelCambioMembresia() {
        JPanel wrap = new JPanel(new BorderLayout(6, 6));
        wrap.setBackground(HotelTheme.FONDO_PANEL);
        wrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel tit = new JLabel("Actualizar Membresía");
        tit.setFont(HotelTheme.SUBTITULO);
        tit.setForeground(HotelTheme.DORADO_CLARO);
        wrap.add(tit, BorderLayout.NORTH);

        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        campos.setBackground(HotelTheme.FONDO_PANEL);

        txtDniBuscar = crearTF(10);
        cmbTipoCliente = new JComboBox<>(TipoCliente.values());
        estilizarCombo(cmbTipoCliente);

        campos.add(lbl("DNI Huésped:"));
        campos.add(txtDniBuscar);
        campos.add(lbl("Nueva Membresía:"));
        campos.add(cmbTipoCliente);

        JButtonStyled btnCambiar = HotelTheme.botonPrimario("💎 Cambiar Membresía");
        btnCambiar.addActionListener(e -> accionCambiarMembresia());
        campos.add(btnCambiar);

        JButtonStyled btnRefresh = HotelTheme.botonSecundario("🔄 Actualizar");
        btnRefresh.addActionListener(e -> actualizarTablaClientes());
        campos.add(btnRefresh);

        wrap.add(campos, BorderLayout.CENTER);

        lblResultadoAccion = new JLabel(" ");
        lblResultadoAccion.setFont(HotelTheme.NORMAL);
        wrap.add(lblResultadoAccion, BorderLayout.SOUTH);

        return wrap;
    }

    // ── Panel inferior: temporadas + simulador ─────────────────────────

    private JPanel panelInferior() {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setBackground(HotelTheme.FONDO);
        p.add(panelTemporadas());
        p.add(panelSimulador());
        return p;
    }

    private JPanel panelTemporadas() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(HotelTheme.FONDO);

        JLabel sub = new JLabel("🗓  Temporadas Disponibles");
        sub.setFont(HotelTheme.SUBTITULO);
        sub.setForeground(HotelTheme.DORADO_CLARO);
        p.add(sub, BorderLayout.NORTH);

        modeloTemporadas = new DefaultTableModel(COLS_TEMPORADAS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaTemporadas = new JTable(modeloTemporadas);
        estilizarTabla(tablaTemporadas);

        JScrollPane scroll = new JScrollPane(tablaTemporadas);
        scroll.getViewport().setBackground(HotelTheme.FONDO_PANEL);
        scroll.setBorder(BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO));
        p.add(scroll, BorderLayout.CENTER);

        return p;
    }

    private JPanel panelSimulador() {
        JPanel wrap = new JPanel(new BorderLayout(6, 6));
        wrap.setBackground(HotelTheme.FONDO_PANEL);
        wrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel tit = new JLabel("🧮  Simulador de Precios");
        tit.setFont(HotelTheme.SUBTITULO);
        tit.setForeground(HotelTheme.DORADO_CLARO);
        wrap.add(tit, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.setBackground(HotelTheme.FONDO_PANEL);

        txtPrecioBase = crearTF(10);
        txtPrecioBase.setText("10000");

        JComboBox<TipoCliente> cmbTipo = new JComboBox<>(TipoCliente.values());
        estilizarCombo(cmbTipo);

        cmbTemporadaSimulacion = new JComboBox<>(TemporadaDescuento.values());
        estilizarCombo(cmbTemporadaSimulacion);

        JSpinner spnNoches = new JSpinner(new SpinnerNumberModel(3, 1, 30, 1));
        estilizarSpinner(spnNoches);

        campos.add(lbl("Precio base/noche ($):"));
        campos.add(txtPrecioBase);
        campos.add(lbl("Tipo de cliente:"));
        campos.add(cmbTipo);
        campos.add(lbl("Temporada:"));
        campos.add(cmbTemporadaSimulacion);
        campos.add(lbl("Cantidad de noches:"));
        campos.add(spnNoches);

        wrap.add(campos, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(4, 4));
        sur.setBackground(HotelTheme.FONDO_PANEL);

        JButtonStyled btnSimular = HotelTheme.botonPrimario("🧮 Calcular");
        btnSimular.addActionListener(e -> {
            try {
                double base   = Double.parseDouble(txtPrecioBase.getText().trim());
                TipoCliente tc = (TipoCliente) cmbTipo.getSelectedItem();
                TemporadaDescuento td = (TemporadaDescuento) cmbTemporadaSimulacion.getSelectedItem();
                int noches    = (int) spnNoches.getValue();

                double tras_temp   = td.aplicar(base);
                double tras_client = tc.aplicar(tras_temp);
                double total       = tras_client * noches;
                double sinDesc     = base * noches;
                double ahorro      = sinDesc - total;

                String html = String.format(
                    "<html><body style='color:#E0D5B5;font-family:monospace'>" +
                    "<b>Precio base:</b> $%.0f/noche<br>" +
                    "<b>Ajuste temporada (%s):</b> $%.0f/noche<br>" +
                    "<b>Descuento cliente (%s):</b> $%.0f/noche<br>" +
                    "<hr style='border-color:#6B5B2B'>" +
                    "<b>Precio final/noche:</b> $%.0f<br>" +
                    "<b>Total (%d noches):</b> $%.0f<br>" +
                    "<span style='color:#4EC94E'><b>Ahorro total: $%.0f</b></span>" +
                    "</body></html>",
                    base, td.getDescripcion(), tras_temp,
                    tc.getNombre(), tras_client,
                    tras_client, noches, total, ahorro
                );
                lblResultadoSimulacion.setText(html);
            } catch (NumberFormatException ex) {
                lblResultadoSimulacion.setText(
                    "<html><span style='color:#FF6B6B'>❌ Ingresá un precio válido.</span></html>");
            }
        });
        sur.add(btnSimular, BorderLayout.NORTH);

        lblResultadoSimulacion = new JLabel("<html><i style='color:#8B8270'>Completá los campos y calculá.</i></html>");
        lblResultadoSimulacion.setFont(HotelTheme.NORMAL);
        lblResultadoSimulacion.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        sur.add(lblResultadoSimulacion, BorderLayout.CENTER);

        wrap.add(sur, BorderLayout.SOUTH);
        return wrap;
    }

    // ── Acciones ───────────────────────────────────────────────────────────────

    private void accionCambiarMembresia() {
        String dni = txtDniBuscar.getText().trim();
        TipoCliente tipo = (TipoCliente) cmbTipoCliente.getSelectedItem();
        if (dni.isEmpty()) {
            mostrarResultado("❌ Ingresá un DNI.", false);
            return;
        }
        String msg = huespedCtrl.cambiarTipoCliente(dni, tipo);
        mostrarResultado(msg, msg.startsWith("✅"));
        actualizarTablaClientes();
    }

    // ── Carga de datos ─────────────────────────────────────────────────────────

    public void actualizarTablaClientes() {
        modeloClientes.setRowCount(0);
        List<Huesped> huespedes = huespedCtrl.obtenerTodos();
        for (Huesped h : huespedes) {
            TipoCliente tc = h.getTipoCliente();
            modeloClientes.addRow(new Object[]{
                h.getDni(),
                h.getNombreCompleto(),
                tc.getIcono() + " " + tc.getNombre(),
                tc.getDescuento() == 0 ? "Sin descuento"
                    : String.format("%.0f%%", tc.getDescuento() * 100),
                tc.getBeneficios()
            });
        }
    }

    private void cargarTemporadas() {
        modeloTemporadas.setRowCount(0);
        for (TemporadaDescuento td : TemporadaDescuento.values()) {
            modeloTemporadas.addRow(new Object[]{
                td.getIcono() + " " + td.getDescripcion(),
                td.esDescuento() ? "Descuento" : (td == TemporadaDescuento.NINGUNA ? "—" : "Recargo"),
                td.getEtiqueta(),
                td.getDescripcion()
            });
        }
    }

    private void mostrarResultado(String msg, boolean exito) {
        lblResultadoAccion.setText(msg);
        lblResultadoAccion.setForeground(exito ? HotelTheme.VERDE : HotelTheme.ROJO);
    }

    // ── Helpers UI ──────────────────────────────────────────────────────────────

    private void estilizarTabla(JTable t) {
        t.setBackground(HotelTheme.FONDO_PANEL);
        t.setForeground(HotelTheme.TEXTO);
        t.setFont(HotelTheme.NORMAL);
        t.setRowHeight(26);
        t.setGridColor(HotelTheme.FONDO_CARD);
        t.setSelectionBackground(HotelTheme.FONDO_CARD);
        t.setSelectionForeground(HotelTheme.DORADO);
        t.getTableHeader().setBackground(HotelTheme.FONDO_CARD);
        t.getTableHeader().setForeground(HotelTheme.DORADO);
        t.getTableHeader().setFont(HotelTheme.BOLD);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
    }

    private <T> void estilizarCombo(JComboBox<T> c) {
        c.setBackground(HotelTheme.FONDO_CARD);
        c.setForeground(HotelTheme.TEXTO);
        c.setFont(HotelTheme.NORMAL);
    }

    private void estilizarSpinner(JSpinner s) {
        ((JSpinner.DefaultEditor) s.getEditor()).getTextField()
            .setBackground(HotelTheme.FONDO_CARD);
        ((JSpinner.DefaultEditor) s.getEditor()).getTextField()
            .setForeground(HotelTheme.TEXTO);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(HotelTheme.TEXTO_GRIS);
        l.setFont(HotelTheme.NORMAL);
        return l;
    }

    private JTextField crearTF(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(HotelTheme.FONDO_CARD);
        tf.setForeground(HotelTheme.TEXTO);
        tf.setCaretColor(HotelTheme.DORADO);
        tf.setFont(HotelTheme.NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return tf;
    }
}
