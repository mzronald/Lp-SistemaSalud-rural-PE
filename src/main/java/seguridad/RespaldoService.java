package seguridad;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import persistencia.ConexionBD;

/** Copias de seguridad SQLite cifradas con AES-256-GCM. */
public final class RespaldoService {
    private final ConexionBD db;
    private final CifradoArchivos cifrado;
    public RespaldoService(ConexionBD db) { this(db,CifradoArchivos.desdeEntorno()); }
    public RespaldoService(ConexionBD db,CifradoArchivos cifrado) { this.db=Objects.requireNonNull(db);this.cifrado=Objects.requireNonNull(cifrado); }

    public Path crearRespaldo(SesionUsuario actor,Path destino) {
        Objects.requireNonNull(actor).exigirAdministrador();
        if(destino==null)throw new IllegalArgumentException("Seleccione el destino del respaldo.");
        Path temporal=null,temporalCifrado=null;
        try {
            Path origen=db.getArchivo();
            if(!Files.exists(origen))throw new IllegalStateException("La base de datos todavía no existe.");
            Path carpeta=destino.toAbsolutePath().getParent();Files.createDirectories(carpeta);
            temporal=Files.createTempFile("salud-rural-backup-",".db");Files.deleteIfExists(temporal);
            // VACUUM INTO produce una instantánea SQLite consistente, incluyendo datos confirmados del WAL.
            String rutaSql=temporal.toAbsolutePath().toString().replace("'","''");
            try(Connection cn=db.abrir();Statement st=cn.createStatement()){st.execute("VACUUM INTO '"+rutaSql+"'");}
            byte[] contenido=Files.readAllBytes(temporal);
            byte[] protegido=cifrado.cifrar(contenido);
            if(Files.exists(destino))throw new IllegalArgumentException("El archivo de respaldo ya existe. Elija otro nombre.");
            temporalCifrado=Files.createTempFile(carpeta,".salud-respaldo-",".tmp");
            Files.write(temporalCifrado,protegido,StandardOpenOption.TRUNCATE_EXISTING);
            try { Files.move(temporalCifrado,destino,StandardCopyOption.ATOMIC_MOVE); }
            catch(AtomicMoveNotSupportedException ex) { Files.move(temporalCifrado,destino); }
            new AuditoriaService(db).registrar(actor,"CREAR_RESPALDO","base_datos",destino.getFileName().toString(),"Respaldo cifrado AES-256-GCM");
            return destino;
        }catch(Exception ex){throw new IllegalStateException("No se pudo crear el respaldo cifrado.",ex);}
        finally{
            if(temporal!=null)try{Files.deleteIfExists(temporal);}catch(Exception ignored){}
            if(temporalCifrado!=null)try{Files.deleteIfExists(temporalCifrado);}catch(Exception ignored){}
        }
    }

    /** Restaura a un destino elegido; nunca sobrescribe automáticamente la base activa. */
    public Path restaurarRespaldo(SesionUsuario actor,Path archivoRespaldo,Path destino) {
        Objects.requireNonNull(actor).exigirAdministrador();
        if(archivoRespaldo==null||destino==null)throw new IllegalArgumentException("Indique el respaldo y el destino.");
        Path temporal=null;
        try {
            byte[] protegido=Files.readAllBytes(archivoRespaldo);
            byte[] claro=cifrado.descifrar(protegido);
            Path absoluto=destino.toAbsolutePath();Files.createDirectories(absoluto.getParent());
            if(Files.exists(absoluto))throw new IllegalArgumentException("El destino ya existe. Elija un archivo nuevo para evitar sobrescribir datos.");
            temporal=Files.createTempFile(absoluto.getParent(),".restauracion-salud-",".db");
            Files.write(temporal,claro,StandardOpenOption.TRUNCATE_EXISTING);
            try(Connection prueba=DriverManager.getConnection("jdbc:sqlite:"+temporal.toAbsolutePath());Statement st=prueba.createStatement();ResultSet rs=st.executeQuery("PRAGMA quick_check")) {
                if(!rs.next()||!"ok".equalsIgnoreCase(rs.getString(1)))throw new IllegalStateException("El archivo descifrado no superó la verificación de integridad SQLite.");
            }
            try { Files.move(temporal,absoluto,StandardCopyOption.ATOMIC_MOVE); }
            catch(AtomicMoveNotSupportedException ex) { Files.move(temporal,absoluto); }
            new AuditoriaService(db).registrar(actor,"RESTAURAR_RESPALDO","base_datos",absoluto.getFileName().toString(),"Restaurado a un archivo independiente");
            return absoluto;
        }catch(Exception ex){throw new IllegalStateException("No se pudo restaurar el respaldo.",ex);}
        finally{if(temporal!=null)try{Files.deleteIfExists(temporal);}catch(Exception ignored){}}
    }

    public static String nombreSugerido(){return "sistema-salud-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))+".srbak";}
}
