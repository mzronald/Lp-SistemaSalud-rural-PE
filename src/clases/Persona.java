package clases;

/**
 * Clase base para representar a una persona.
 * No contiene lógica de interfaz ni acceso a almacenamiento.
 */
public abstract class Persona {
    private String nombre;

    protected Persona(String nombre) {
        setNombre(nombre);
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        if (limpio.length() < 2 || limpio.length() > 100) {
            throw new IllegalArgumentException("El nombre debe tener entre 2 y 100 caracteres.");
        }
        this.nombre = limpio;
    }
}
