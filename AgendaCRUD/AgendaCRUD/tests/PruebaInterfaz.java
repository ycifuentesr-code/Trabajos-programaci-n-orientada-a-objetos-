import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class PruebaInterfaz {
    public static void main(String[] args) throws Exception {
        Path temporal = Files.createTempFile("agenda-gui", ".txt");
        AgendaGUI[] ventana = new AgendaGUI[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                ventana[0] = new AgendaGUI(new ArchivoContactos(temporal.toString()));
                ventana[0].setVisible(true);
                ArrayList<JTextField> campos = componentes(ventana[0], JTextField.class);
                JTable tabla = componentes(ventana[0], JTable.class).get(0);
                String[][] datos = {{"Ana Maria", "3000000001"}, {"Carlos Perez", "3000000002"}, {"Laura Gomez", "3000000003"}};
                for (String[] contacto : datos) {
                    campos.get(0).setText(contacto[0]); campos.get(1).setText(contacto[1]);
                    boton(ventana[0], "Create").doClick();
                }
                boton(ventana[0], "Read").doClick();
                verificar(tabla.getRowCount() == 3, "Create y Read en interfaz");
                tabla.setRowSelectionInterval(0, 0);
                campos.get(1).setText("3000000004");
                boton(ventana[0], "Update").doClick();
                verificar(tabla.getValueAt(0, 1).equals("3000000004"), "Update en interfaz");
            });
            Robot robot = new Robot(); robot.waitForIdle();
            Rectangle rect = ventana[0].getBounds();
            BufferedImage captura = robot.createScreenCapture(rect);
            ImageIO.write(captura, "png", new File(args[0]));
            SwingUtilities.invokeAndWait(() -> {
                JTable tabla = componentes(ventana[0], JTable.class).get(0);
                tabla.setRowSelectionInterval(1, 1);
                Timer timer = new Timer(200, e -> {
                    for (Window w : Window.getWindows()) {
                        if (w instanceof JDialog && w.isShowing()) {
                            for (JOptionPane pane : componentes(w, JOptionPane.class)) pane.setValue(JOptionPane.YES_OPTION);
                        }
                    }
                });
                timer.setRepeats(true); timer.start();
                try { boton(ventana[0], "Delete").doClick(); } finally { timer.stop(); }
                verificar(tabla.getRowCount() == 2, "Delete en interfaz");
            });
            robot.waitForIdle();
            ImageIO.write(robot.createScreenCapture(rect), "png", new File(args[1]));
            verificar(new ArchivoContactos(temporal.toString()).read().size() == 2, "Persistencia desde interfaz");
        } finally {
            if (ventana[0] != null) SwingUtilities.invokeAndWait(() -> ventana[0].dispose());
            Files.deleteIfExists(temporal);
        }
    }
    private static JButton boton(Container ventana, String nombre) {
        for (JButton b : componentes(ventana, JButton.class)) if (nombre.equals(b.getText())) return b;
        throw new AssertionError(nombre);
    }
    private static <T extends Component> ArrayList<T> componentes(Container raiz, Class<T> tipo) {
        ArrayList<T> lista = new ArrayList<>();
        for (Component c : raiz.getComponents()) {
            if (tipo.isInstance(c)) lista.add(tipo.cast(c));
            if (c instanceof Container) lista.addAll(componentes((Container)c, tipo));
        }
        return lista;
    }
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
        System.out.println("OK: " + mensaje);
    }
}
