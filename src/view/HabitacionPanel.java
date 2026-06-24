package view;

import controller.HabitacionController;
import model.Habitacion;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * MVC - View: Panel de gestión de habitaciones.
 * SOLID - SRP: Solo se ocupa de mostrar y capturar datos de habitaciones.
 * No tiene lógica de negocio; delega todo al controller.
 */
public class HabitacionPanel extends JPanel {

    private final HabitacionController controller;

    private JTable tabla;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbTipo;
    private JTextField txtNumero, txtPiso;
    private JCheckBox chkOpcion1, chkOpcion2;
    private JSpinner spnExtra;
    private JLabel lblOpcion1, lblOpcion2, lblExtra;
    private JLabel lblResultado;

    private static final String[] TIPOS = {"Simple", "Doble", "Suite", "Familiar"};
    private static final String[] COLUMNAS = {
        "Nro.", "Tipo", "Piso", "Precio/Noche", "Capacidad", "Estado"
    };

    public HabitacionPanel(HabitacionController controller) {
        this.controller = controller;
        setBackground(HotelTheme.FONDO);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        construirUI();
        actualizarTabla();
    }

    private void construirUI() {
        // ── Título ────────────────────────────────────────────────
        JLabel titulo = new JLabel("🛏  Gestión de Habitaciones");
        titulo.setFont(HotelTheme.TITULO);
        titulo.setForeground(HotelTheme.DORADO);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        // ── Tabla ─────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(tableModel);
        estilizarTabla(tabla);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(HotelTheme.FONDO_PANEL);
        scroll.setBorder(BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO, 1));
        add(scroll, BorderLayout.CENTER);

        // ── Panel Formulario ─────────────────────────────────────
        add(construirFormulario(), BorderLayout.SOUTH);
    }

    private JPanel construirFormulario() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(HotelTheme.FONDO_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO, 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel tit = new JLabel("Nueva Habitación");
        tit.setFont(HotelTheme.SUBTITULO);
        tit.setForeground(HotelTheme.DORADO_CLARO);
        panel.add(tit, BorderLayout.NORTH);

        // ── Campos ────────────────────────────────────────────────
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        campos.setBackground(HotelTheme.FONDO_PANEL);

        cmbTipo   = crearCombo(TIPOS);
        txtNumero = crearTextField(5);
        txtPiso   = crearTextField(3);

        lblOpcion1 = crearLabel("Vista Mar:");
        chkOpcion1 = crearCheckbox();
        lblOpcion2 = crearLabel("Desayuno:");
        chkOpcion2 = crearCheckbox();
        lblExtra   = crearLabel("Camas:");
        spnExtra   = new JSpinner(new SpinnerNumberModel(2, 1, 6, 1));
        estilizarSpinner(spnExtra);

        campos.add(crearLabel("Tipo:"));      campos.add(cmbTipo);
        campos.add(crearLabel("Número:"));    campos.add(txtNumero);
        campos.add(crearLabel("Piso:"));      campos.add(txtPiso);
        campos.add(lblOpcion1);               campos.add(chkOpcion1);
        campos.add(lblOpcion2);               campos.add(chkOpcion2);
        campos.add(lblExtra);                 campos.add(spnExtra);

        cmbTipo.addActionListener(e -> actualizarCamposDinamicos());
        actualizarCamposDinamicos();
        panel.add(campos, BorderLayout.CENTER);

        // ── Botones + resultado ───────────────────────────────────
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botones.setBackground(HotelTheme.FONDO_PANEL);

        JButtonStyled btnAgregar  = HotelTheme.botonPrimario("➕ Agregar");
        JButtonStyled btnEliminar = HotelTheme.botonPeligro("🗑 Eliminar");
        JButtonStyled btnRefresh  = HotelTheme.botonSecundario("🔄 Actualizar");

        btnAgregar.addActionListener(e  -> agregarHabitacion());
        btnEliminar.addActionListener(e -> eliminarHabitacion());
        btnRefresh.addActionListener(e  -> actualizarTabla());

        lblResultado = new JLabel(" ");
        lblResultado.setFont(HotelTheme.NORMAL);
        lblResultado.setForeground(HotelTheme.VERDE);

        botones.add(btnAgregar); botones.add(btnEliminar); botones.add(btnRefresh);
        botones.add(lblResultado);
        panel.add(botones, BorderLayout.SOUTH);

        return panel;
    }

    // ── Acciones ─────────────────────────────────────────────────

    private void agregarHabitacion() {
        try {
            int numero = Integer.parseInt(txtNumero.getText().trim());
            int piso   = Integer.parseInt(txtPiso.getText().trim());
            String tipo = (String) cmbTipo.getSelectedItem();
            String msg;

            switch (tipo) {
                case "Simple":
                    msg = controller.registrarSimple(numero, piso, chkOpcion1.isSelected());
                    break;
                case "Doble":
                    msg = controller.registrarDoble(numero, piso, chkOpcion2.isSelected());
                    break;
                case "Suite":
                    msg = controller.registrarSuite(numero, piso,
                            (int) spnExtra.getValue(), chkOpcion1.isSelected());
                    break;
                default: // Familiar
                    msg = controller.registrarFamiliar(numero, piso,
                            (int) spnExtra.getValue(), chkOpcion2.isSelected());
                    break;
            }
            mostrarMensaje(msg);
            actualizarTabla();
            limpiarFormulario();
        } catch (NumberFormatException ex) {
            mostrarMensaje("❌ Número y piso deben ser enteros.");
        }
    }

    private void eliminarHabitacion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarMensaje("⚠ Seleccioná una habitación de la tabla."); return; }
        int numero = (int) tableModel.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar habitación Nro." + numero + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            mostrarMensaje(controller.eliminarHabitacion(numero));
            actualizarTabla();
        }
    }

    // ── Helpers UI ───────────────────────────────────────────────

    public void actualizarTabla() {
        tableModel.setRowCount(0);
        List<Habitacion> lista = controller.obtenerTodas();
        for (Habitacion h : lista) {
            tableModel.addRow(new Object[]{
                h.getNumero(), h.getTipo(), h.getPiso(),
                String.format("$%.0f", h.getPrecioPorNoche()),
                h.getCapacidadMaxima() + " pax",
                h.getEstado()
            });
        }
        // Colorear filas por estado
        tabla.setDefaultRenderer(Object.class, new EstadoRenderer());
    }

    private void actualizarCamposDinamicos() {
        String tipo = (String) cmbTipo.getSelectedItem();
        lblOpcion1.setVisible(false); chkOpcion1.setVisible(false);
        lblOpcion2.setVisible(false); chkOpcion2.setVisible(false);
        lblExtra.setVisible(false);   spnExtra.setVisible(false);

        switch (tipo) {
            case "Simple":
                lblOpcion1.setText("Vista Mar:"); lblOpcion1.setVisible(true); chkOpcion1.setVisible(true);
                break;
            case "Doble":
                lblOpcion2.setText("c/ Desayuno:"); lblOpcion2.setVisible(true); chkOpcion2.setVisible(true);
                break;
            case "Suite":
                lblOpcion1.setText("Jacuzzi:"); lblOpcion1.setVisible(true); chkOpcion1.setVisible(true);
                lblExtra.setText("Ambientes:"); lblExtra.setVisible(true); spnExtra.setVisible(true);
                break;
            case "Familiar":
                lblOpcion2.setText("c/ Litera:"); lblOpcion2.setVisible(true); chkOpcion2.setVisible(true);
                lblExtra.setText("Camas:"); lblExtra.setVisible(true); spnExtra.setVisible(true);
                break;
        }
        revalidate(); repaint();
    }

    private void mostrarMensaje(String msg) {
        lblResultado.setText(msg);
        lblResultado.setForeground(msg.startsWith("✅") ? HotelTheme.VERDE : HotelTheme.ROJO);
    }

    private void limpiarFormulario() {
        txtNumero.setText(""); txtPiso.setText("");
        chkOpcion1.setSelected(false); chkOpcion2.setSelected(false);
        spnExtra.setValue(2);
    }

    // ── Factory helpers ─────────────────────────────────────────
    private JLabel crearLabel(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(HotelTheme.TEXTO_GRIS); l.setFont(HotelTheme.NORMAL);
        return l;
    }
    private JTextField crearTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(HotelTheme.FONDO_CARD); tf.setForeground(HotelTheme.TEXTO);
        tf.setCaretColor(HotelTheme.DORADO);
        tf.setFont(HotelTheme.NORMAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HotelTheme.DORADO_OSCURO),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        return tf;
    }
    private JComboBox<String> crearCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(HotelTheme.FONDO_CARD); cb.setForeground(HotelTheme.TEXTO);
        cb.setFont(HotelTheme.NORMAL);
        return cb;
    }
    private JCheckBox crearCheckbox() {
        JCheckBox cb = new JCheckBox();
        cb.setBackground(HotelTheme.FONDO_PANEL);
        return cb;
    }
    private void estilizarSpinner(JSpinner s) {
        s.setBackground(HotelTheme.FONDO_CARD);
        ((JSpinner.DefaultEditor)s.getEditor()).getTextField()
            .setBackground(HotelTheme.FONDO_CARD);
        ((JSpinner.DefaultEditor)s.getEditor()).getTextField()
            .setForeground(HotelTheme.TEXTO);
    }
    private void estilizarTabla(JTable t) {
        t.setBackground(HotelTheme.FONDO_PANEL);
        t.setForeground(HotelTheme.TEXTO);
        t.setFont(HotelTheme.NORMAL);
        t.setRowHeight(28);
        t.setGridColor(HotelTheme.FONDO_CARD);
        t.setSelectionBackground(HotelTheme.FONDO_CARD);
        t.setSelectionForeground(HotelTheme.DORADO);
        t.getTableHeader().setBackground(HotelTheme.FONDO_CARD);
        t.getTableHeader().setForeground(HotelTheme.DORADO);
        t.getTableHeader().setFont(HotelTheme.BOLD);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
    }

    /** Renderer que colorea la columna Estado */
    private class EstadoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, focus, row, col);
            setBackground(sel ? HotelTheme.FONDO_CARD : HotelTheme.FONDO_PANEL);
            setForeground(HotelTheme.TEXTO);
            if (col == 5) {
                boolean ocup = "Ocupada".equals(value);
                setForeground(ocup ? HotelTheme.ROJO : HotelTheme.VERDE);
                setFont(HotelTheme.BOLD);
            } else {
                setFont(HotelTheme.NORMAL);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return this;
        }
    }
}
