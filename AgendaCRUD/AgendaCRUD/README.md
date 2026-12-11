# Agenda de contactos - CRUD en Java

Actividad 6 de Programacion Orientada a Objetos, 2026-2S. Aplicacion de escritorio en Java Swing que permite crear, consultar, modificar y eliminar contactos almacenados en un archivo de texto.

## Autor
Yuliany Cifuentes Rondón (c.c 1000295231)

Docente: Walter Hugo Arboleda Mazo — Universidad Nacional de Colombia, Sede Medellín

## Requisitos
- JDK 17 o superior (probado con JDK 21).
- VS Code con Extension Pack for Java, NetBeans o una terminal con Java instalado.
- No requiere dependencias externas ni base de datos.

## Ejecucion
En Windows tambien puede ejecutar `ejecutar.bat` con el JDK instalado.

Abra la carpeta del proyecto en VS Code y ejecute `src/Main.java` con Run Java. Alternativamente, desde una terminal en la raiz del proyecto:

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

En Windows PowerShell, si su version de javac no expande el comodin, use:

```powershell
javac -encoding UTF-8 -d out src/Main.java src/AgendaGUI.java src/ArchivoContactos.java src/Contacto.java
java -cp out Main
```

El archivo `friendsContact.txt` se crea automaticamente en el directorio de trabajo. Cada linea tiene el formato `Nombre!Telefono`, codificado en UTF-8. Ejemplo ficticio: `Ana Maria!3000000001`.

## Funcionalidades
| Boton | Operacion |
| --- | --- |
| Create | Ingresar nombre y telefono y guardar un nuevo contacto. |
| Read | Consultar todos los registros almacenados y refrescar la tabla. |
| Update | Seleccionar una fila, editar los campos y guardar los cambios. |
| Delete | Seleccionar una fila y confirmar su eliminacion. |
| Limpiar | Vaciar campos y cancelar la seleccion. |

El nombre debe estar presente y no puede incluir el separador `!` ni saltos de linea. El telefono debe tener diez digitos. No se permiten nombres (sin distinguir mayusculas) ni telefonos duplicados. La tabla no permite edicion directa.

## Estructura
- `src/Main.java`: punto de entrada de la aplicacion.
- `src/AgendaGUI.java`: interfaz Swing y eventos de botones.
- `src/ArchivoContactos.java`: operaciones CRUD con RandomAccessFile.
- `src/Contacto.java`: modelo y validacion de datos.
- `tests/`: pruebas del archivo y de los botones de la interfaz.
- `docs/`: capturas reales, diagramas y resultados de pruebas.

## Evidencias
![Interfaz de la aplicación](docs/interfaz.png)

![Interfaz luego de actualizar un contacto](docs/interfaz-update.png)

![Interfaz luego de eliminar un contacto](docs/interfaz-delete.png)

### Diagrama de clases
![Diagrama de clases](docs/clases.png)

### Diagrama de casos de uso
![Diagrama de casos de uso](docs/casos.png)

## Pruebas
```bash
javac -encoding UTF-8 -d out src/*.java tests/*.java
java -cp out PruebaCRUD
java -cp out PruebaInterfaz docs/interfaz-update.png docs/interfaz-delete.png
```
La segunda prueba requiere un entorno grafico. Ambas usan archivos temporales, sin modificar los contactos del usuario. Consulte [resultados de pruebas](docs/pruebas.txt).

## Material guia
GeeksforGeeks. [File Handling in Java with CRUD operations](https://www.geeksforgeeks.org/java/file-handling-in-java-with-crud-operations/). La aplicacion adapta el ejemplo de contactos y el uso de RandomAccessFile a una interfaz grafica Swing. Para update y delete se reescribe el archivo y se ajusta su longitud; se emplean comparaciones de cadenas por contenido y cierre automatico de recursos.
