package seguridad;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** Cifrado autenticado AES-256-GCM para campos personales que deben recuperarse. */
public final class CifradoDatos {
    private static final String VARIABLE = "SISTEMA_RURAL_AES_KEY";
    private static final String PREFIJO = "enc:v1:";
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final byte[] clave;

    public CifradoDatos(byte[] clave) {
        if (clave == null || clave.length != 32)
            throw new IllegalArgumentException("La clave AES debe contener exactamente 32 bytes.");
        this.clave = clave.clone();
    }

    public static CifradoDatos desdeEntorno() {
        String valor = System.getenv(VARIABLE);
        if (valor == null || valor.isBlank())
            throw new IllegalStateException("Falta configurar " + VARIABLE + ". Consulte README.md.");
        try {
            return new CifradoDatos(Base64.getDecoder().decode(valor));
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("La clave AES debe ser Base64 y contener 32 bytes.", ex);
        }
    }

    public String cifrar(String contexto, String texto) {
        if (texto == null) throw new IllegalArgumentException("No se puede cifrar un valor nulo.");
        try {
            byte[] nonce = new byte[NONCE_BYTES];
            RANDOM.nextBytes(nonce);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(clave, "AES"), new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(contexto.getBytes(StandardCharsets.UTF_8));
            byte[] cifrado = cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer = ByteBuffer.allocate(nonce.length + cifrado.length);
            buffer.put(nonce).put(cifrado);
            return PREFIJO + Base64.getEncoder().encodeToString(buffer.array());
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo cifrar un dato personal.", ex);
        }
    }

    public String descifrar(String contexto, String valor) {
        if (valor == null || !valor.startsWith(PREFIJO))
            throw new IllegalStateException("Se encontró un dato sin cifrar o con formato desconocido. No se mostrará.");
        try {
            byte[] datos = Base64.getDecoder().decode(valor.substring(PREFIJO.length()));
            if (datos.length <= NONCE_BYTES) throw new IllegalArgumentException("Contenido cifrado incompleto.");
            ByteBuffer buffer = ByteBuffer.wrap(datos);
            byte[] nonce = new byte[NONCE_BYTES]; buffer.get(nonce);
            byte[] contenido = new byte[buffer.remaining()]; buffer.get(contenido);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(clave, "AES"), new GCMParameterSpec(TAG_BITS, nonce));
            cipher.updateAAD(contexto.getBytes(StandardCharsets.UTF_8));
            return new String(cipher.doFinal(contenido), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo descifrar el dato. Verifique la clave y la integridad de la base de datos.", ex);
        }
    }
}
