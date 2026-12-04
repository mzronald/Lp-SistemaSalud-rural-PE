package seguridad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import persistencia.ConexionBD;

/** Registro y seguimiento administrativo de solicitudes ARCO. */
public final class GestionArcoService {
    public static final List<String> TIPOS = List.of("ACCESO", "RECTIFICACION", "CANCELACION", "OPOSICION");
    public static final List<String> ESTADOS = List.of("PENDIENTE", "EN_REVISION", "ATENDIDA", "RECHAZADA");
    private final ConexionBD db;
    private final CifradoDatos cifrado;
    public GestionArcoService(ConexionBD db) { this(db, CifradoDatos.desdeEntorno()); }
    public GestionArcoService(ConexionBD db, CifradoDatos cifrado) { this.db = Objects.requireNonNull(db); this.cifrado = Objects.requireNonNull(cifrado); }

    public int registrar(SesionUsuario actor, String tipo, Integer codigoPaciente, String descripcion) {
        Objects.requireNonNull(actor).exigirEdicion();
        if (!TIPOS.contains(tipo)) throw new IllegalArgumentException("Tipo ARCO no válido.");
        if (descripcion == null || descripcion.isBlank() || descripcion.trim().length() > 1000)
            throw new IllegalArgumentException("Describa la solicitud (máximo 1000 caracteres).");
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO solicitudes_arco(fecha_solicitud,tipo,paciente_codigo,descripcion,estado,registrado_por) VALUES(?,?,?,?, 'PENDIENTE',?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,LocalDateTime.now().toString());
            ps.setString(2,tipo); if(codigoPaciente==null) ps.setNull(3,Types.INTEGER); else ps.setInt(3,codigoPaciente);
            ps.setString(4,cifrado.cifrar("solicitudes_arco.descripcion",descripcion.trim())); ps.setString(5,actor.usuario()); ps.executeUpdate();
            int id; try(ResultSet keys=ps.getGeneratedKeys()){id=keys.next()?keys.getInt(1):-1;}
            new AuditoriaService(db).registrar(actor,"REGISTRAR_SOLICITUD_ARCO","solicitudes_arco",String.valueOf(id),"Tipo="+tipo);
            return id;
        } catch(SQLException ex) { throw new IllegalStateException("No se pudo registrar la solicitud ARCO. Verifique el código del paciente.",ex); }
    }

    public List<String[]> listar(SesionUsuario actor) {
        Objects.requireNonNull(actor).exigirAdministrador();
        List<String[]> lista=new ArrayList<>();
        try(Connection cn=db.abrir();Statement st=cn.createStatement();ResultSet rs=st.executeQuery(
                 "SELECT id,fecha_solicitud,tipo,COALESCE(CAST(paciente_codigo AS TEXT),'—'),descripcion,estado,registrado_por,respuesta FROM solicitudes_arco ORDER BY id DESC")) {
            while(rs.next()) {
                String respuestaGuardada = rs.getString(8);
                String respuesta = (respuestaGuardada == null || respuestaGuardada.isBlank())
                        ? "" : cifrado.descifrar("solicitudes_arco.respuesta", respuestaGuardada);
                lista.add(new String[]{String.valueOf(rs.getInt(1)),rs.getString(2),rs.getString(3),rs.getString(4),
                        cifrado.descifrar("solicitudes_arco.descripcion",rs.getString(5)),rs.getString(6),rs.getString(7),respuesta});
            }
            return lista;
        } catch(SQLException ex){throw new IllegalStateException("No se pudieron consultar las solicitudes ARCO.",ex);}
    }

    public void actualizarEstado(SesionUsuario actor,int id,String estado,String respuesta) {
        Objects.requireNonNull(actor).exigirAdministrador();
        if(!ESTADOS.contains(estado)) throw new IllegalArgumentException("Estado no válido.");
        if(respuesta==null) respuesta="";
        if(respuesta.length()>1000) throw new IllegalArgumentException("La respuesta no debe superar 1000 caracteres.");
        try(Connection cn=db.abrir();PreparedStatement ps=cn.prepareStatement(
                "UPDATE solicitudes_arco SET estado=?,respuesta=?,fecha_cierre=? WHERE id=?")) {
            ps.setString(1,estado);ps.setString(2,respuesta.isBlank()?null:cifrado.cifrar("solicitudes_arco.respuesta",respuesta.trim()));
            ps.setString(3,(estado.equals("ATENDIDA")||estado.equals("RECHAZADA"))?LocalDateTime.now().toString():null);
            ps.setInt(4,id);if(ps.executeUpdate()!=1)throw new IllegalArgumentException("No existe la solicitud indicada.");
            new AuditoriaService(db).registrar(actor,"ACTUALIZAR_SOLICITUD_ARCO","solicitudes_arco",String.valueOf(id),"Estado="+estado);
        }catch(SQLException ex){throw new IllegalStateException("No se pudo actualizar la solicitud.",ex);}
    }
}
