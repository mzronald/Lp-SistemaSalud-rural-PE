package clases;

/**
 * Entidad de paciente. En esta primera etapa el DNI se mantiene en memoria
 * para trabajar únicamente con datos ficticios. El cifrado se implementará
 * en la etapa de seguridad antes de usar datos reales.
 */
public class Paciente extends Persona {
    private final int codigo;
    private String dni;
    private int edad;

    public Paciente(int codigo, String nombre, String dni, int edad) {
        super(nombre);
        if (codigo <= 0) {
            throw new IllegalArgumentException("El código debe ser un número positivo.");
        }
        this.codigo = codigo;
        setDni(dni);
        setEdad(edad);
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDni() {
        return dni;
    }

    /**
     * Devuelve una versión apta para mostrar en pantalla.
     * No sustituye al cifrado del dato almacenado.
     */
    public String getDniEnmascarado() {
        return "****" + dni.substring(4);
    }

    public void setDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe contener exactamente 8 dígitos.");
        }
        this.dni = dni;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 0 || edad > 120) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y 120 años.");
        }
        this.edad = edad;
    }

    @Override
    public String toString() {
        return "Paciente{codigo=" + codigo
                + ", nombre='" + getNombre()
                + "', dni='" + getDniEnmascarado()
                + "', edad=" + edad + "}";
    }
}
