import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ArchivoContactos {
    private final File archivo;

    public ArchivoContactos(String ruta) {
        archivo = new File(ruta);
    }

    // RandomAccessFile lee los bytes de cada linea; se recupera el texto UTF-8.
    public ArrayList<Contacto> read() throws IOException {
        ArrayList<Contacto> contactos = new ArrayList<>();
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            while (raf.getFilePointer() < raf.length()) {
                String linea = new String(raf.readLine().getBytes(StandardCharsets.ISO_8859_1),
                        StandardCharsets.UTF_8);
                if (linea.isEmpty()) continue;
                String[] datos = linea.split("!", -1);
                if (datos.length != 2) throw new IOException("Registro invalido: " + linea);
                try {
                    contactos.add(new Contacto(datos[0], datos[1]));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Registro invalido: " + linea, ex);
                }
            }
        }
        return contactos;
    }

    public void create(Contacto nuevo) throws IOException {
        ArrayList<Contacto> contactos = read();
        validarDuplicado(contactos, nuevo, -1);
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            raf.seek(raf.length());
            raf.write((nuevo + "\n").getBytes(StandardCharsets.UTF_8));
        }
    }

    public void update(String nombreOriginal, Contacto nuevo) throws IOException {
        ArrayList<Contacto> contactos = read();
        int indice = buscar(contactos, nombreOriginal);
        validarDuplicado(contactos, nuevo, indice);
        contactos.set(indice, nuevo);
        guardar(contactos);
    }

    public void delete(String nombre) throws IOException {
        ArrayList<Contacto> contactos = read();
        contactos.remove(buscar(contactos, nombre));
        guardar(contactos);
    }

    private int buscar(ArrayList<Contacto> contactos, String nombre) {
        for (int i = 0; i < contactos.size(); i++) {
            if (contactos.get(i).getNombre().equalsIgnoreCase(nombre)) return i;
        }
        throw new IllegalArgumentException("El contacto no existe.");
    }

    private void validarDuplicado(ArrayList<Contacto> contactos, Contacto nuevo, int excluir) {
        for (int i = 0; i < contactos.size(); i++) {
            Contacto actual = contactos.get(i);
            if (i != excluir && (actual.getNombre().equalsIgnoreCase(nuevo.getNombre())
                    || actual.getTelefono().equals(nuevo.getTelefono()))) {
                throw new IllegalArgumentException("El nombre o telefono ya esta registrado.");
            }
        }
    }

    // Reescribe los registros y trunca cualquier contenido anterior sobrante.
    private void guardar(ArrayList<Contacto> contactos) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            raf.seek(0);
            for (Contacto contacto : contactos) {
                raf.write((contacto + "\n").getBytes(StandardCharsets.UTF_8));
            }
            raf.setLength(raf.getFilePointer());
        }
    }
}
