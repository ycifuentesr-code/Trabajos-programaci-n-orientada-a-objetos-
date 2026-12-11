import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AgendaGUI ventana = new AgendaGUI(new ArchivoContactos("friendsContact.txt"));
            ventana.setVisible(true);
        });
    }
}
