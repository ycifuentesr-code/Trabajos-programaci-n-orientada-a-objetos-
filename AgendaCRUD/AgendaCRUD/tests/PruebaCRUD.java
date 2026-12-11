import java.nio.file.Files;
import java.nio.file.Path;

public class PruebaCRUD {
    public static void main(String[] args) throws Exception {
        Path ruta = Files.createTempFile("agenda-prueba", ".txt");
        try {
            ArchivoContactos archivo = new ArchivoContactos(ruta.toString());
            verificar(archivo.read().isEmpty(), "Archivo inicial vacio");
            archivo.create(new Contacto("Ana Maria", "3000000001"));
            archivo.create(new Contacto("Carlos", "3000000002"));
            verificar(archivo.read().size() == 2, "Create y Read");
            try {
                archivo.create(new Contacto("ana maria", "3000000003"));
                throw new AssertionError("Duplicado permitido");
            } catch (IllegalArgumentException esperado) { System.out.println("OK: Nombre duplicado rechazado"); }
            try {
                archivo.create(new Contacto("Luis", "3000000002"));
                throw new AssertionError("Telefono duplicado permitido");
            } catch (IllegalArgumentException esperado) { System.out.println("OK: Telefono duplicado rechazado"); }
            archivo.update("Ana Maria", new Contacto("Ana", "3000000004"));
            verificar(archivo.read().get(0).toString().equals("Ana!3000000004"), "Update");
            archivo.delete("Carlos");
            verificar(archivo.read().size() == 1, "Delete");
            ArchivoContactos segundaInstancia = new ArchivoContactos(ruta.toString());
            verificar(segundaInstancia.read().get(0).getNombre().equals("Ana"), "Persistencia");
            verificar(Files.readString(ruta).equals("Ana!3000000004\n"), "Archivo de texto sin residuos");
            try {
                new Contacto("Luis", "123");
                throw new AssertionError("Telefono invalido permitido");
            } catch (IllegalArgumentException esperado) { System.out.println("OK: Telefono invalido rechazado"); }
        } finally { Files.deleteIfExists(ruta); }
    }
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
        System.out.println("OK: " + mensaje);
    }
}
