package seguridad;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** Cifrado AES-256-GCM para respaldos binarios completos. */
public final class CifradoArchivos {
    private static final byte[] MAGIC = "SRBK1".getBytes(StandardCharsets.US_ASCII);
    private static final int NONCE = 12;
    private final byte[] key;
    public CifradoArchivos(byte[] key) {
        if(key==null||key.length!=32)throw new IllegalArgumentException("La clave AES debe tener 32 bytes.");
        this.key=key.clone();
    }
    public static CifradoArchivos desdeEntorno() {
        String v=System.getenv("SISTEMA_RURAL_AES_KEY");
        if(v==null||v.isBlank())throw new IllegalStateException("Falta SISTEMA_RURAL_AES_KEY.");
        try{return new CifradoArchivos(Base64.getDecoder().decode(v));}
        catch(IllegalArgumentException ex){throw new IllegalStateException("La clave AES no es Base64 válida.",ex);}
    }
    public byte[] cifrar(byte[] claro) {
        try {
            byte[] nonce=new byte[NONCE];new SecureRandom().nextBytes(nonce);
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));c.updateAAD(MAGIC);
            byte[] enc=c.doFinal(claro);
            return ByteBuffer.allocate(MAGIC.length+NONCE+enc.length).put(MAGIC).put(nonce).put(enc).array();
        }catch(Exception ex){throw new IllegalStateException("No se pudo cifrar el respaldo.",ex);}
    }
    public byte[] descifrar(byte[] archivo) {
        try {
            if(archivo==null||archivo.length<MAGIC.length+NONCE+16)throw new IllegalArgumentException("Respaldo incompleto.");
            byte[] magic=Arrays.copyOfRange(archivo,0,MAGIC.length);
            if(!Arrays.equals(magic,MAGIC))throw new IllegalArgumentException("Formato de respaldo desconocido.");
            ByteBuffer b=ByteBuffer.wrap(archivo);b.position(MAGIC.length);byte[] nonce=new byte[NONCE];b.get(nonce);
            byte[] enc=new byte[b.remaining()];b.get(enc);
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));c.updateAAD(MAGIC);
            return c.doFinal(enc);
        }catch(Exception ex){throw new IllegalStateException("No se pudo validar/descifrar el respaldo. Revise la clave y su integridad.",ex);}
    }
}
