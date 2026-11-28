package persistencia;

import clases.Atencion;
import clases.Cita;
import clases.EstadoCita;
import clases.Paciente;
import seguridad.CifradoDatos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación JDBC/SQLite de los repositorios del sistema. */
public class RepositorioSaludSQLite implements RepositorioSalud {
    private final ConexionBD db;
    private final CifradoDatos cifrado;

    public RepositorioSaludSQLite(ConexionBD db) {
        this(db, CifradoDatos.desdeEntorno());
    }

    /** Constructor alternativo para pruebas automatizadas con clave efímera. */
    public RepositorioSaludSQLite(ConexionBD db, CifradoDatos cifrado) {
        this.db = db;
        this.cifrado = cifrado;
        InicializadorBD.inicializar(db, cifrado);
    }

    @Override public void guardarPaciente(Paciente p) {
        String sql = "INSERT INTO pacientes(codigo,nombre,huella_dni,dni_enmascarado,edad) VALUES(?,?,?,?,?)";
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getCodigo()); ps.setString(2, cifrado.cifrar("pacientes.nombre", p.getNombre()));
            ps.setString(3, p.getHuellaDni()); ps.setString(4, p.getDniEnmascarado()); ps.setInt(5, p.getEdad());
            ps.executeUpdate();
        } catch (SQLException ex) { throw traducir("No se pudo guardar el paciente. Verifique que el código y DNI no estén duplicados.", ex); }
    }

    @Override public Optional<Paciente> buscarPacientePorCodigo(int codigo) {
        return consultarPaciente("SELECT * FROM pacientes WHERE codigo=?", codigo);
    }

    @Override public Optional<Paciente> buscarPacientePorHuella(String huella) {
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement("SELECT * FROM pacientes WHERE huella_dni=?")) {
            ps.setString(1, huella);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(mapPaciente(rs)) : Optional.empty(); }
        } catch (SQLException ex) { throw traducir("No se pudo buscar el paciente.", ex); }
    }

    @Override public boolean existeCodigoPaciente(int codigo) { return existe("SELECT 1 FROM pacientes WHERE codigo=?", codigo); }
    @Override public boolean existeHuellaPaciente(String huella) {
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM pacientes WHERE huella_dni=?")) {
            ps.setString(1, huella); try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException ex) { throw traducir("No se pudo verificar el DNI.", ex); }
    }

    @Override public List<Paciente> listarPacientes() {
        List<Paciente> lista = new ArrayList<>();
        try (Connection cn = db.abrir(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM pacientes ORDER BY codigo")) {
            while (rs.next()) lista.add(mapPaciente(rs)); return lista;
        } catch (SQLException ex) { throw traducir("No se pudieron listar los pacientes.", ex); }
    }

    @Override public Cita guardarCita(Cita c) {
        String sql = "INSERT INTO citas(codigo,paciente_codigo,fecha_hora,estado,fecha_registro) VALUES(?,?,?,?,?)";
        try (Connection cn = db.abrir(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1,c.getCodigo()); ps.setInt(2,c.getPaciente().getCodigo());
            ps.setString(3,c.getFechaHora().toString()); ps.setString(4,c.getEstado().name());
            ps.setString(5,c.getFechaRegistro().toString()); ps.executeUpdate(); return c;
        } catch (SQLException ex) { throw traducir("No se pudo guardar la cita.", ex); }
    }

    @Override public Optional<Cita> buscarCitaPorCodigo(int codigo) {
        String sql = "SELECT c.*, p.nombre,p.huella_dni,p.dni_enmascarado,p.edad FROM citas c JOIN pacientes p ON p.codigo=c.paciente_codigo WHERE c.codigo=?";
        try (Connection cn=db.abrir(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,codigo); try(ResultSet rs=ps.executeQuery()) { return rs.next()?Optional.of(mapCita(rs)):Optional.empty(); }
        } catch(SQLException ex) { throw traducir("No se pudo buscar la cita.",ex); }
    }

    @Override public boolean existeConflictoCita(int codigoPaciente, LocalDateTime fechaHora) {
        String sql="SELECT 1 FROM citas WHERE paciente_codigo=? AND fecha_hora=? AND estado <> 'CANCELADA' LIMIT 1";
        try(Connection cn=db.abrir(); PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,codigoPaciente); ps.setString(2,fechaHora.toString()); try(ResultSet rs=ps.executeQuery()){return rs.next();}
        } catch(SQLException ex){throw traducir("No se pudo verificar el horario de la cita.",ex);}
    }

    @Override public void actualizarEstadoCita(int codigo, EstadoCita estado) {
        try(Connection cn=db.abrir(); PreparedStatement ps=cn.prepareStatement("UPDATE citas SET estado=? WHERE codigo=?")) {
            ps.setString(1,estado.name()); ps.setInt(2,codigo); if(ps.executeUpdate()==0) throw new IllegalArgumentException("No existe la cita indicada.");
        } catch(SQLException ex){throw traducir("No se pudo actualizar el estado de la cita.",ex);}
    }

    @Override public List<Cita> listarCitas() {
        String sql="SELECT c.*,p.nombre,p.huella_dni,p.dni_enmascarado,p.edad FROM citas c JOIN pacientes p ON p.codigo=c.paciente_codigo ORDER BY c.fecha_hora";
        List<Cita> lista=new ArrayList<>();
        try(Connection cn=db.abrir(); Statement st=cn.createStatement(); ResultSet rs=st.executeQuery(sql)){while(rs.next())lista.add(mapCita(rs));return lista;}
        catch(SQLException ex){throw traducir("No se pudieron listar las citas.",ex);}
    }

    @Override public int siguienteCodigoCita() { return siguiente("citas"); }

    @Override public Atencion guardarAtencion(Atencion a) {
        String sql="INSERT INTO atenciones(codigo,paciente_codigo,fecha_hora,descripcion) VALUES(?,?,?,?)";
        try(Connection cn=db.abrir();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setInt(1,a.getCodigo());ps.setInt(2,a.getPaciente().getCodigo());ps.setString(3,a.getFechaHora().toString());ps.setString(4,cifrado.cifrar("atenciones.descripcion", a.getDescripcion()));ps.executeUpdate();return a;
        }catch(SQLException ex){throw traducir("No se pudo guardar la atención.",ex);}
    }

    @Override public List<Atencion> listarAtenciones() {
        String sql="SELECT a.*,p.nombre,p.huella_dni,p.dni_enmascarado,p.edad FROM atenciones a JOIN pacientes p ON p.codigo=a.paciente_codigo ORDER BY a.fecha_hora DESC";
        List<Atencion> lista=new ArrayList<>();
        try(Connection cn=db.abrir();Statement st=cn.createStatement();ResultSet rs=st.executeQuery(sql)){
            while(rs.next()){Paciente p=Paciente.desdePersistencia(rs.getInt("paciente_codigo"), cifrado.descifrar("pacientes.nombre", rs.getString("nombre")),
                    rs.getString("huella_dni"), rs.getString("dni_enmascarado"), rs.getInt("edad"));
                lista.add(new Atencion(rs.getInt("codigo"),p,LocalDateTime.parse(rs.getString("fecha_hora")),cifrado.descifrar("atenciones.descripcion", rs.getString("descripcion"))));}return lista;
        }catch(SQLException ex){throw traducir("No se pudieron listar las atenciones.",ex);}
    }

    @Override public int siguienteCodigoAtencion() { return siguiente("atenciones"); }

    private Optional<Paciente> consultarPaciente(String sql,int codigo){
        try(Connection cn=db.abrir();PreparedStatement ps=cn.prepareStatement(sql)){ps.setInt(1,codigo);try(ResultSet rs=ps.executeQuery()){return rs.next()?Optional.of(mapPaciente(rs)):Optional.empty();}}
        catch(SQLException ex){throw traducir("No se pudo buscar el paciente.",ex);}
    }
    private boolean existe(String sql,int valor){try(Connection cn=db.abrir();PreparedStatement ps=cn.prepareStatement(sql)){ps.setInt(1,valor);try(ResultSet rs=ps.executeQuery()){return rs.next();}}catch(SQLException ex){throw traducir("No se pudo verificar el registro.",ex);}}
    private int siguiente(String tabla){
        if(!tabla.equals("citas")&&!tabla.equals("atenciones"))throw new IllegalArgumentException("Tabla no permitida");
        try(Connection cn=db.abrir();Statement st=cn.createStatement();ResultSet rs=st.executeQuery("SELECT COALESCE(MAX(codigo),0)+1 FROM "+tabla)){return rs.next()?rs.getInt(1):1;}
        catch(SQLException ex){throw traducir("No se pudo generar el código.",ex);}
    }
    private Paciente mapPaciente(ResultSet rs)throws SQLException{
        return Paciente.desdePersistencia(rs.getInt("codigo"),cifrado.descifrar("pacientes.nombre",rs.getString("nombre")),rs.getString("huella_dni"),rs.getString("dni_enmascarado"),rs.getInt("edad"));
    }
    private Cita mapCita(ResultSet rs)throws SQLException{
        Paciente p=Paciente.desdePersistencia(rs.getInt("paciente_codigo"), cifrado.descifrar("pacientes.nombre", rs.getString("nombre")),
                rs.getString("huella_dni"), rs.getString("dni_enmascarado"), rs.getInt("edad"));
        return Cita.desdePersistencia(rs.getInt("codigo"),p,LocalDateTime.parse(rs.getString("fecha_hora")),EstadoCita.valueOf(rs.getString("estado")),LocalDateTime.parse(rs.getString("fecha_registro")));
    }
    private IllegalStateException traducir(String mensaje,SQLException ex){return new IllegalStateException(mensaje,ex);}
}
