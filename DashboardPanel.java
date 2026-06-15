package view;

import controller.HuespedController;
import model.Huesped;
import model.TipoCliente;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * MVC - View: Panel de gestión de huéspedes.
 * SOLID - SRP: Exclusivamente la vista de huéspedes.
 */
public class HuespedPanel extends JPanel {

    private final HuespedController controller;

    private JTable tabla;
    private DefaultTableModel tableModel;
    private JTextField txtDni, txtNombre, txtApellido, txtEmail, txtTelefono, txtNacionalidad;
    private JComboBox<TipoCliente> cmbTipo;
    private JTextField txtBuscar;
    private JLabel lblResultado;

    private static final String[] COLUMNAS = {
        "DNI", "Nombre", "Apellido", "Email", "Teléfono", "Nacionalidad", "Membresía"
    };

    public HuespedPanel(HuespedController controller) {
        this.controller = controller;
        setBackground(HotelTheme.FONDO);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        actualizarTabla();
    }

    private void construirUI() {
        JLabel titulo = new JLabel("👤  Gestión de Huéspedes");
        titulo.setFont(HotelTheme.TITULO);
        titulo.setForeground(HotelTheme.DORADO);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(tableModel);
        estilizarTabla(tabla);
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

        JLabel tit = new JLabel("Registrar Huésped");
        tit.setFont(HotelTheme.SUBTITULO); tit.setForeground(HotelTheme.DORADO_CLARO);
        wrap.add(tit, BorderLayout.NORTH);

        // Campos: 2 filas x 4 columnas para acomodar el combo de membresía
        JPanel campos = new JPanel(new GridLayout(2, 4, 8, 8));
        campos.setBackground(HotelTheme.FONDO_PANEL);

        txtDni          = crearTextField();
        txtNombre       = crearTextField();
        txtApellido     = crearTextField();
        txtEmail        = crearTextField();
        txtTelefono     = crearTextField();
        txtNacionalidad = crearTextField();
        cmbTipo         = new JComboBox<>(TipoCliente.values());
        cmbTipo.setBackground(HotelTheme.FONDO_CARD);
        cmbTipo.setForeground(HotelTheme.TEXTO);
        cmbTipo.setFont(HotelTheme.NORMAL);

        JPanel pCmbTipo = new JPanel(new BorderLayout(4, 2));
        pCmbTipo.setBackground(HotelTheme.FONDO_PANEL);
        JLabel lCmb = new JLabel("Membresía:");
        lCmb.setForeground(HotelTheme.TEXTO_GRIS); lCmb.setFont(HotelTheme.PEQUEÑA);
        pCmbTipo.add(lCmb, BorderLayout.NORTH);
        pCmbTipo.add(cmbTipo, BorderLayout.CENTER);

        campos.add(labeledField("DNI:",          txtDni));
        campos.add(labeledField("Nombre:",       txtNombre));
        campos.add(labeledField("Apellido:",     txtApellido));
        campos.add(labeledField("Email:",        txtEmail));
        campos.add(labeledField("Teléfono:",     txtTelefono));
        campos.add(labeledField("Nacionalidad:", txtNacionalidad));
        campos.add(pCmbTipo);
        campos.add(new JPanel() {{ setBackground(HotelTheme.FONDO_PANEL); }}); // spacer
        wrap.add(campos, BorderLayout.CENTER);

        // Búsqueda + botones
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bottom.setBackground(HotelTheme.FONDO_PANEL);

        txtBuscar = crearTextField();
        txtBuscar.setPreferredSize(new Dimension(160, 30));
        JButtonStyled btnBuscar   = HotelTheme.botonSecundario("🔍 Buscar");
        JButtonStyled btnAgregar  = HotelTheme.botonPrimario("➕ Registrar");
        JButtonStyled btnEliminar = HotelTheme.botonPeligro("🗑 Eliminar");
        JButtonStyled btnRefresh  = HotelTheme.botonSecundario("🔄 Todos");

        btnAgregar.addActionListener(e  -> registrarHuesped());
        btnEliminar.addActionListener(e -> eliminarHuesped());
        btnBuscar.addActionListener(e   -> buscarHuesped());
        btnRefresh.addActionListener(e  -> actualizarTabla());

        lblResultado = new JLabel(" ");
        lblResultado.setFont(HotelTheme.NORMAL);

        bottom.add(new JLabel("Buscar:") {{ setForeground(HotelTheme.TEXTO_GRIS); setFont(HotelTheme.NORMAL); }});
        bottom.add(txtBuscar); bottom.add(btnBuscar);
        bottom.add(Box.createHorizontalStrut(20));
        bottom.add(btnAgregar); bottom.add(btnEliminar); bottom.add(btnRefresh);
        bottom.add(lblResultado);
        wrap.add(bottom, BorderLayout.SOUTH);

        return wrap;
    }

    // ── Acciones ──────────────────────────────────────────────────────

    private void registrarHuesped() {
        TipoCliente tipo = (TipoCliente) cmbTipo.getSelectedItem();
        String msg = controller.registrarHuesped(
            txtDni.getText().trim(), txtNombre.getText().trim(),
            txtApellido.getText().trim(), txtEmail.getText().trim(),
            txtTelefono.getText().trim(), txtNacionalidad.getText().trim(),
            tipo
        );
        mostrarMensaje(msg);
        actualizarTabla();
        limpiarFormulario();
    }

    private void eliminarHuesped() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarMensaje("⚠ Seleccioná un huésped de la tabla."); return; }
        String dni = (String) tableModel.getValueAt(fila, 0);
        int c = JOptionPane.showConfirmDialog(this, "¿Eliminar huésped DNI " + dni + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            mostrarMensaje(controller.eliminarHuesped(dni));
            actualizarTabla();
        }
    }

    private void buscarHuesped() {
        String q = txtBuscar.getText().trim();
        if (q.isEmpty()) { actualizarTabla(); return; }
        List<Huesped> resultados = controller.buscarPorNombre(q);
        tableModel.setRowCount(0);
        for (Huesped h : resultados) agregarFila(h);
        mostrarMensaje("🔍 " + resultados.size() + " resultado(s) para \"" + q + "\"");
    }

    public void actualizarTabla() {
        tableModel.setRowCount(0);
        for (Huesped h : controller.obtenerTodos()) agregarFila(h);
    }

    private void agregarFila(Huesped h) {
        tableModel.addRow(new Object[]{
            h.getDni(), h.getNombre(), h.getApellido(),
            h.getEmail(), h.getTelefono(), h.getNacionalidad(),
            h.getTipoCliente().getIcono() + " " + h.getTipoCliente().getNombre()
        });
    }

    private void mostrarMensaje(String msg) {
        lblResultado.setText(msg);
        lblResultado.setForeground(msg.startsWith("✅") || msg.startsWith("🔍")
            ? HotelTheme.VERDE : HotelTheme.ROJO);
    }

    private void limpiarFormulario() {
        txtDni.setText(""); txtNombre.setText(""); txtApellido.setText("");
        txtEmail.setText(""); txtTelefono.setText(""); txtNacionalidad.setText("");
        cmbTipo.setSelectedIndex(0);
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private JTextField crearTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(HotelTheme.FONDO_CARD); tf.setForeground(HotelTheme.TEXTO);
        tf.setCaretColor(HotelTheme.DORADO); tf.setFont(HotelTheme.NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return tf;
    }

    private JPanel labeledField(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setBackground(HotelTheme.FONDO_PANEL);
        JLabel l = new JLabel(label);
        l.setForeground(HotelTheme.TEXTO_GRIS); l.setFont(HotelTheme.PEQUEÑA);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void estilizarTabla(JTable t) {
        t.setBackground(HotelTheme.FONDO_PANEL); t.setForeground(HotelTheme.TEXTO);
        t.setFont(HotelTheme.NORMAL); t.setRowHeight(28);
        t.setGridColor(HotelTheme.FONDO_CARD);
        t.setSelectionBackground(HotelTheme.FONDO_CARD);
        t.setSelectionForeground(HotelTheme.DORADO);
        t.getTableHeader().setBackground(HotelTheme.FONDO_CARD);
        t.getTableHeader().setForeground(HotelTheme.DORADO);
        t.getTableHeader().setFont(HotelTheme.BOLD);
        t.setShowHorizontalLines(true); t.setShowVerticalLines(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setBackground(sel ? HotelTheme.FONDO_CARD : HotelTheme.FONDO_PANEL);
                setForeground(HotelTheme.TEXTO); setFont(HotelTheme.NORMAL);
                // Destacar membresía
                if (col == 6 && val != null) {
                    String v = val.toString();
                    if (v.contains("Premium"))  setForeground(HotelTheme.DORADO);
                    else if (v.contains("Oro")) setForeground(HotelTheme.NARANJA);
                    else if (v.contains("Plata")) setForeground(new Color(0xAAAAAA));
                    setFont(HotelTheme.BOLD);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }
}
