package seguridad;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import persistencia.ConexionBD;

/** Autenticación local con PBKDF2-HMAC-SHA256, sal aleatoria y roles. */
public final class AutenticacionService {
    private static final int ITERACIONES = 310_000;
    private static final int BYTES_HASH = 32;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ConexionBD db;

    public AutenticacionService(ConexionBD db) {
        this.db = Objects.requireNonNull(db);
        crearEsquema();
    }

    public boolean necesitaAdministradorInicial() {
        try (Connection cn = db.abrir(); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo consultar usuarios.", ex); }
    }

    public void crearAdministradorInicial(String usuario, char[] clave) {
        try {
            validarUsuarioYClave(usuario, clave);
            try (Connection cn = db.abrir()) {
                cn.setAutoCommit(false);
                try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios")) {
                    if (rs.next() && rs.getInt(1) != 0) throw new IllegalStateException("El administrador inicial ya fue creado.");
                }
                insertarUsuario(cn, usuario, clave, RolUsuario.ADMINISTRADOR);
                registrarAuditoria(cn, usuario, "CREAR_ADMIN_INICIAL", "usuarios", null, "Configuración inicial");
                cn.commit();
            }
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo crear el administrador inicial.", ex); }
        finally { limpiar(clave); }
    }

    public Optional<SesionUsuario> autenticar(String usuario, char[] clave) {
        try {
            if (usuario == null || usuario.isBlank() || clave == null) return Optional.empty();
            try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement(
                    "SELECT id,usuario,salt,hash,iteraciones,rol,activo FROM usuarios WHERE usuario=? COLLATE NOCASE")) {
                ps.setString(1, usuario.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt("activo") != 1) {
                        registrarAuditoria(cn, "ANONIMO", "LOGIN_FALLIDO", "usuarios", null, "Credenciales no válidas");
                        return Optional.empty();
                    }
                    byte[] salt = Base64.getDecoder().decode(rs.getString("salt"));
                    byte[] esperado = Base64.getDecoder().decode(rs.getString("hash"));
                    byte[] recibido = derivar(clave, salt, rs.getInt("iteraciones"));
                    if (!MessageDigest.isEqual(esperado, recibido)) {
                        registrarAuditoria(cn, usuario.trim(), "LOGIN_FALLIDO", "usuarios", String.valueOf(rs.getInt("id")), "Credenciales no válidas");
                        return Optional.empty();
                    }
                    int id = rs.getInt("id");
                    String nombre = rs.getString("usuario");
                    RolUsuario rol = RolUsuario.valueOf(rs.getString("rol"));
                    try (PreparedStatement up = cn.prepareStatement("UPDATE usuarios SET ultimo_acceso=? WHERE id=?")) {
                        up.setString(1, LocalDateTime.now().toString()); up.setInt(2, id); up.executeUpdate();
                    }
                    registrarAuditoria(cn, nombre, "LOGIN_CORRECTO", "usuarios", String.valueOf(id), "Inicio de sesión");
                    return Optional.of(new SesionUsuario(id, nombre, rol));
                }
            }
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo autenticar el usuario.", ex); }
        finally { limpiar(clave); }
    }

    public void crearUsuario(SesionUsuario actor, String usuario, char[] clave, RolUsuario rol) {
        try {
            Objects.requireNonNull(actor).exigirAdministrador();
            validarUsuarioYClave(usuario, clave); Objects.requireNonNull(rol);
            try (Connection cn = db.abrir()) {
                insertarUsuario(cn, usuario, clave, rol);
                registrarAuditoria(cn, actor.usuario(), "CREAR_USUARIO", "usuarios", usuario.trim(), "Rol=" + rol);
            }
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo crear el usuario. Verifique que no exista.", ex); }
        finally { limpiar(clave); }
    }

    public List<String[]> listarUsuarios(SesionUsuario actor) {
        Objects.requireNonNull(actor).exigirAdministrador();
        List<String[]> salida = new ArrayList<>();
        try (Connection cn = db.abrir(); Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id,usuario,rol,activo,creado,ultimo_acceso FROM usuarios ORDER BY usuario")) {
            while (rs.next()) salida.add(new String[]{String.valueOf(rs.getInt(1)),rs.getString(2),rs.getString(3),
                    rs.getInt(4)==1?"Activo":"Inactivo",rs.getString(5),Objects.toString(rs.getString(6),"—")});
            return salida;
        } catch (SQLException ex) { throw new IllegalStateException("No se pudieron listar los usuarios.", ex); }
    }

    public void cambiarEstadoUsuario(SesionUsuario actor, int id, boolean activo) {
        Objects.requireNonNull(actor).exigirAdministrador();
        if (actor.id() == id && !activo) throw new IllegalArgumentException("No puede desactivar su propia cuenta.");
        try (Connection cn = db.abrir()) {
            if (!activo) {
                try (PreparedStatement q = cn.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE rol='ADMINISTRADOR' AND activo=1 AND id<>?")) {
                    q.setInt(1,id); try(ResultSet rs=q.executeQuery()) {
                        if(rs.next() && rs.getInt(1)==0) throw new IllegalArgumentException("No se puede desactivar el último administrador activo.");
                    }
                }
            }
            try (PreparedStatement ps = cn.prepareStatement("UPDATE usuarios SET activo=? WHERE id=?")) {
                ps.setInt(1, activo?1:0); ps.setInt(2,id);
                if (ps.executeUpdate()!=1) throw new IllegalArgumentException("No existe el usuario indicado.");
            }
            registrarAuditoria(cn, actor.usuario(), activo?"ACTIVAR_USUARIO":"DESACTIVAR_USUARIO", "usuarios", String.valueOf(id), "Cambio de estado");
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo cambiar el estado del usuario.", ex); }
    }

    public void restablecerClave(SesionUsuario actor, int id, char[] nuevaClave) {
        try {
            Objects.requireNonNull(actor).exigirAdministrador();
            validarUsuarioYClave("usuario.valido", nuevaClave);
            byte[] salt=new byte[16];RANDOM.nextBytes(salt);byte[] hash=derivar(nuevaClave,salt,ITERACIONES);
            try(Connection cn=db.abrir();PreparedStatement ps=cn.prepareStatement("UPDATE usuarios SET salt=?,hash=?,iteraciones=? WHERE id=?")) {
                ps.setString(1,Base64.getEncoder().encodeToString(salt));ps.setString(2,Base64.getEncoder().encodeToString(hash));
                ps.setInt(3,ITERACIONES);ps.setInt(4,id);if(ps.executeUpdate()!=1)throw new IllegalArgumentException("No existe el usuario indicado.");
                registrarAuditoria(cn,actor.usuario(),"RESTABLECER_CLAVE","usuarios",String.valueOf(id),"Credencial restablecida por administrador");
            }
        }catch(SQLException ex){throw new IllegalStateException("No se pudo restablecer la contraseña.",ex);}
        finally{limpiar(nuevaClave);}
    }

    private static void limpiar(char[] clave) {
        if (clave != null) Arrays.fill(clave, '\0');
    }

    private void crearEsquema() {
        try (Connection cn = db.abrir(); Statement st = cn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, usuario TEXT NOT NULL UNIQUE COLLATE NOCASE, salt TEXT NOT NULL, hash TEXT NOT NULL, iteraciones INTEGER NOT NULL, rol TEXT NOT NULL CHECK(rol IN ('ADMINISTRADOR','REGISTRADOR','CONSULTA')), activo INTEGER NOT NULL DEFAULT 1 CHECK(activo IN (0,1)), creado TEXT NOT NULL, ultimo_acceso TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS auditoria (id INTEGER PRIMARY KEY AUTOINCREMENT, fecha_hora TEXT NOT NULL, usuario TEXT NOT NULL, accion TEXT NOT NULL, entidad TEXT NOT NULL, referencia TEXT, detalle TEXT NOT NULL)");
            st.execute("CREATE TRIGGER IF NOT EXISTS auditoria_no_update BEFORE UPDATE ON auditoria BEGIN SELECT RAISE(ABORT,'La auditoría es de solo anexado'); END");
            st.execute("CREATE TRIGGER IF NOT EXISTS auditoria_no_delete BEFORE DELETE ON auditoria BEGIN SELECT RAISE(ABORT,'La auditoría es de solo anexado'); END");
            st.execute("CREATE TABLE IF NOT EXISTS solicitudes_arco (id INTEGER PRIMARY KEY AUTOINCREMENT, fecha_solicitud TEXT NOT NULL, tipo TEXT NOT NULL CHECK(tipo IN ('ACCESO','RECTIFICACION','CANCELACION','OPOSICION')), paciente_codigo INTEGER, descripcion TEXT NOT NULL, estado TEXT NOT NULL CHECK(estado IN ('PENDIENTE','EN_REVISION','ATENDIDA','RECHAZADA')), registrado_por TEXT NOT NULL, fecha_cierre TEXT, respuesta TEXT, FOREIGN KEY(paciente_codigo) REFERENCES pacientes(codigo) ON DELETE SET NULL)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_auditoria_fecha ON auditoria(fecha_hora)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_arco_estado ON solicitudes_arco(estado,fecha_solicitud)");
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo preparar el módulo de seguridad.", ex); }
    }

    private void insertarUsuario(Connection cn, String usuario, char[] clave, RolUsuario rol) throws SQLException {
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        byte[] hash = derivar(clave, salt, ITERACIONES);
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO usuarios(usuario,salt,hash,iteraciones,rol,creado) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1, usuario.trim()); ps.setString(2, Base64.getEncoder().encodeToString(salt));
            ps.setString(3, Base64.getEncoder().encodeToString(hash)); ps.setInt(4, ITERACIONES);
            ps.setString(5, rol.name()); ps.setString(6, LocalDateTime.now().toString()); ps.executeUpdate();
        }
    }

    private static void validarUsuarioYClave(String usuario, char[] clave) {
        if (usuario == null || !usuario.trim().matches("[A-Za-z0-9._-]{4,40}"))
            throw new IllegalArgumentException("El usuario debe tener entre 4 y 40 caracteres (letras, números, punto, guion o guion bajo).");
        if (clave == null || clave.length < 12 || !contiene(clave, Character::isUpperCase)
                || !contiene(clave, Character::isLowerCase) || !contiene(clave, Character::isDigit)
                || !contiene(clave, c -> !Character.isLetterOrDigit(c)))
            throw new IllegalArgumentException("La contraseña debe tener 12 caracteres como mínimo e incluir mayúscula, minúscula, número y símbolo.");
    }
    private interface CharTest { boolean test(char c); }
    private static boolean contiene(char[] chars, CharTest test) { for(char c:chars) if(test.test(c)) return true; return false; }
    private static byte[] derivar(char[] clave, byte[] salt, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(clave, salt, iteraciones, BYTES_HASH * 8);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception ex) { throw new IllegalStateException("No se pudo procesar la credencial.", ex); }
        finally { spec.clearPassword(); }
    }
    private void registrarAuditoria(String usuario, String accion, String entidad, String referencia, String detalle) {
        try (Connection cn = db.abrir()) { registrarAuditoria(cn, usuario, accion, entidad, referencia, detalle); }
        catch (SQLException ex) { throw new IllegalStateException("No se pudo registrar el evento de auditoría.", ex); }
    }
    private static void registrarAuditoria(Connection cn, String usuario, String accion, String entidad, String referencia, String detalle) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("INSERT INTO auditoria(fecha_hora,usuario,accion,entidad,referencia,detalle) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1,LocalDateTime.now().toString()); ps.setString(2,usuario); ps.setString(3,accion);
            ps.setString(4,entidad); ps.setString(5,referencia); ps.setString(6,detalle); ps.executeUpdate();
        }
    }
}
