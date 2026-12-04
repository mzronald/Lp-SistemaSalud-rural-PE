package seguridad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import persistencia.ConexionBD;

/** Consulta y registro de eventos de seguridad sin almacenar datos personales sensibles. */
public final class AuditoriaService {
    private final ConexionBD db;
    public AuditoriaService(ConexionBD db) { this.db = Objects.requireNonNull(db); }

    public void registrar(SesionUsuario actor, String accion, String entidad, String referencia, String detalle) {
        Objects.requireNonNull(actor);
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO auditoria(fecha_hora,usuario,accion,entidad,referencia,detalle) VALUES(?,?,?,?,?,?)")) {
            ps.setString(1, LocalDateTime.now().toString()); ps.setString(2, actor.usuario());
            ps.setString(3, accion); ps.setString(4, entidad); ps.setString(5, referencia);
            ps.setString(6, detalle == null ? "" : detalle.substring(0, Math.min(250, detalle.length()))); ps.executeUpdate();
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo registrar la auditoría.", ex); }
    }

    public List<String[]> ultimos(SesionUsuario actor, int limite) {
        Objects.requireNonNull(actor).exigirAdministrador();
        int n = Math.max(1, Math.min(limite, 500));
        List<String[]> salida = new ArrayList<>();
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement(
                "SELECT fecha_hora,usuario,accion,entidad,referencia,detalle FROM auditoria ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1,n); try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) salida.add(new String[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),
                        Objects.toString(rs.getString(5),""),rs.getString(6)});
            }
            return salida;
        } catch (SQLException ex) { throw new IllegalStateException("No se pudo consultar la auditoría.", ex); }
    }
}
