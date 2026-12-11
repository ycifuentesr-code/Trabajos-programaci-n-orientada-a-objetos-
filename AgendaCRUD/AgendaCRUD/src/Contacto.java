public class Contacto {
    private final String nombre;
    private final String telefono;

    public Contacto(String nombre, String telefono) {
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
        if (this.nombre.isEmpty() || this.nombre.matches("(?s).*[!\\r\\n].*")) {
            throw new IllegalArgumentException("Ingrese un nombre valido, sin ! ni saltos de linea.");
        }
        if (!this.telefono.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("El telefono debe tener 10 digitos.");
        }
    }

    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String toString() { return nombre + "!" + telefono; }
}
