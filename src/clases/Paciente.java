package clases;

import seguridad.ProteccionDni;

/**
 * Entidad de paciente. Conserva una huella HMAC-SHA256 del DNI y una versión
 * enmascarada para mostrarla en pantalla; no conserva el DNI original.
 */
public class Paciente extends Persona {
    private final int codigo;
    private String huellaDni;
    private String dniEnmascarado;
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

    public String getHuellaDni() {
        return huellaDni;
    }

    /** Devuelve el DNI parcialmente oculto para su visualización. */
    public String getDniEnmascarado() {
        return dniEnmascarado;
    }

    public void setDni(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe contener exactamente 8 dígitos.");
        }
        this.huellaDni = ProteccionDni.generarHmac(dni);
        this.dniEnmascarado = "****" + dni.substring(4);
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
