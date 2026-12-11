import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class AgendaGUI extends JFrame {
    private final ArchivoContactos archivo;
    private final JTextField nombre = new JTextField(24);
    private final JTextField telefono = new JTextField(24);
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre", "Telefono"}, 0) {
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel estado = new JLabel("Listo.");
    private String seleccionado;

    public AgendaGUI(ArchivoContactos archivo) {
        super("Agenda de contactos - CRUD");
        this.archivo = archivo;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(740, 490);
        setLocationRelativeTo(null);
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        setContentPane(contenido);

        JPanel superior = new JPanel();
        superior.setLayout(new BoxLayout(superior, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Agenda de contactos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        superior.add(titulo);
        JLabel subtitulo = new JLabel("Gestion de registros en archivo de texto | RandomAccessFile");
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        superior.add(subtitulo);
        superior.add(Box.createVerticalStrut(18));
        JPanel campos = new JPanel(new GridLayout(2, 2, 10, 8));
        campos.setAlignmentX(Component.LEFT_ALIGNMENT);
        campos.add(new JLabel("Nombre")); campos.add(nombre);
        campos.add(new JLabel("Telefono (10 digitos)")); campos.add(telefono);
        superior.add(campos);
        superior.add(Box.createVerticalStrut(12));
        JPanel botones = new JPanel(new GridLayout(1, 5, 8, 0));
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        agregarBoton(botones, "Create", () -> crear());
        agregarBoton(botones, "Read", () -> leer());
        agregarBoton(botones, "Update", () -> actualizar());
        agregarBoton(botones, "Delete", () -> eliminar());
        agregarBoton(botones, "Limpiar", () -> limpiar());
        superior.add(botones);
        contenido.add(superior, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(27);
        tabla.setFillsViewportHeight(true);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int fila = tabla.getSelectedRow();
                seleccionado = modelo.getValueAt(fila, 0).toString();
                nombre.setText(seleccionado);
                telefono.setText(modelo.getValueAt(fila, 1).toString());
                estado.setText("Seleccionado: " + seleccionado);
            }
        });
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel inferior = new JPanel(new BorderLayout(0, 6));
        inferior.add(new JLabel("Seleccione una fila para modificar o eliminar un contacto."), BorderLayout.NORTH);
        inferior.add(estado, BorderLayout.SOUTH);
        contenido.add(inferior, BorderLayout.SOUTH);
        leer();
    }

    private void agregarBoton(JPanel panel, String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(e -> accion.run());
        panel.add(boton);
    }

    private void cargarTabla() throws IOException {
        java.util.ArrayList<Contacto> contactos = archivo.read();
        modelo.setRowCount(0);
        for (Contacto c : contactos) modelo.addRow(new String[]{c.getNombre(), c.getTelefono()});
    }

    private void crear() {
        try {
            archivo.create(new Contacto(nombre.getText(), telefono.getText()));
            cargarTabla(); limpiar(); estado.setText("Contacto creado correctamente.");
        } catch (IOException | IllegalArgumentException ex) { error(ex); }
    }

    private void leer() {
        try {
            cargarTabla(); limpiar(); estado.setText("Registros encontrados: " + modelo.getRowCount());
        } catch (IOException ex) { error(ex); }
    }

    private void actualizar() {
        try {
            verificarSeleccion();
            archivo.update(seleccionado, new Contacto(nombre.getText(), telefono.getText()));
            cargarTabla(); limpiar(); estado.setText("Contacto actualizado correctamente.");
        } catch (IOException | IllegalArgumentException ex) { error(ex); }
    }

    private void eliminar() {
        try {
            verificarSeleccion();
            int respuesta = JOptionPane.showConfirmDialog(this, "Eliminar a " + seleccionado + "?",
                    "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                archivo.delete(seleccionado);
                cargarTabla(); limpiar(); estado.setText("Contacto eliminado correctamente.");
            }
        } catch (IOException | IllegalArgumentException ex) { error(ex); }
    }

    private void verificarSeleccion() {
        if (seleccionado == null) throw new IllegalArgumentException("Seleccione un contacto de la tabla.");
    }

    private void limpiar() {
        tabla.clearSelection(); seleccionado = null;
        nombre.setText(""); telefono.setText(""); estado.setText("Listo.");
        nombre.requestFocusInWindow();
    }

    private void error(Exception ex) {
        estado.setText("No se completo la operacion.");
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
