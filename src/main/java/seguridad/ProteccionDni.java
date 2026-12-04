package seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Genera huellas HMAC-SHA256 para comparar DNI sin conservar el número original.
 * La clave se obtiene de la variable de entorno SISTEMA_RURAL_HMAC_KEY (Base64).
 */
public final class ProteccionDni {
    private static final String VARIABLE_CLAVE = "SISTEMA_RURAL_HMAC_KEY";
    private static final String ALGORITMO = "HmacSHA256";

    private ProteccionDni() {
    }

    /** Valida la clave HMAC al iniciar y borra la copia temporal decodificada. */
    public static void validarConfiguracion() {
        byte[] clave = obtenerClave();
        Arrays.fill(clave, (byte) 0);
    }

    public static String generarHmac(String dni) {
        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe contener exactamente 8 dígitos.");
        }

        try {
            byte[] clave = obtenerClave();
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(clave, ALGORITMO));
            byte[] huella = mac.doFinal(dni.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(huella);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar la huella HMAC del DNI.", ex);
        }
    }

    public static boolean coincide(String huellaGuardada, String dniIngresado) {
        if (dniIngresado == null) {
            return false;
        }
        return coincidenHuellas(huellaGuardada, generarHmac(dniIngresado));
    }

    /** Compara dos huellas codificadas en Base64 en tiempo constante. */
    public static boolean coincidenHuellas(String primera, String segunda) {
        if (primera == null || segunda == null) {
            return false;
        }
        try {
            byte[] huellaA = Base64.getDecoder().decode(primera);
            byte[] huellaB = Base64.getDecoder().decode(segunda);
            return MessageDigest.isEqual(huellaA, huellaB);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] obtenerClave() {
        String valor = System.getenv(VARIABLE_CLAVE);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar la variable de entorno " + VARIABLE_CLAVE + ". "
                    + "Consulte README.md para generar y configurar la clave.");
        }

        byte[] clave;
        try {
            clave = Base64.getDecoder().decode(valor);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("La clave HMAC debe estar codificada en Base64.", ex);
        }
        if (clave.length < 32) {
            throw new IllegalStateException("La clave HMAC debe contener al menos 32 bytes.");
        }
        return clave;
    }
}
