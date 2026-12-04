package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import seguridad.CifradoDatos;

/** Inicializa/migra el esquema cifrado y crea las tablas de seguridad de la etapa 2. */
public final class InicializadorBD {
    private static final int VERSION_ESQUEMA = 3;
    private InicializadorBD() { }

    public static void inicializar(ConexionBD db, CifradoDatos cifrado) {
        try (Connection cn = db.abrir()) {
            int version;
            try (Statement st=cn.createStatement();ResultSet rs=st.executeQuery("PRAGMA user_version")){rs.next();version=rs.getInt(1);}
            if(version<2) {
                try(Statement st=cn.createStatement()){st.execute("PRAGMA foreign_keys = OFF");}
                cn.setAutoCommit(false);
                try {
                    if(tablaExiste(cn,"pacientes")) migrarDatosAnteriores(cn,cifrado);
                    else crearTablas(cn);
                    try(Statement st=cn.createStatement()){
                        st.execute("CREATE INDEX IF NOT EXISTS idx_citas_paciente_fecha ON citas(paciente_codigo, fecha_hora)");
                        st.execute("PRAGMA user_version = 2");
                    }
                    cn.commit();
                }catch(Exception ex){cn.rollback();throw ex;}
                finally{cn.setAutoCommit(true);try(Statement st=cn.createStatement()){st.execute("PRAGMA foreign_keys = ON");}}
            }
            try(Statement st=cn.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, usuario TEXT NOT NULL UNIQUE COLLATE NOCASE, salt TEXT NOT NULL, hash TEXT NOT NULL, iteraciones INTEGER NOT NULL, rol TEXT NOT NULL CHECK(rol IN ('ADMINISTRADOR','REGISTRADOR','CONSULTA')), activo INTEGER NOT NULL DEFAULT 1 CHECK(activo IN (0,1)), creado TEXT NOT NULL, ultimo_acceso TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS auditoria (id INTEGER PRIMARY KEY AUTOINCREMENT, fecha_hora TEXT NOT NULL, usuario TEXT NOT NULL, accion TEXT NOT NULL, entidad TEXT NOT NULL, referencia TEXT, detalle TEXT NOT NULL)");
                st.execute("CREATE TRIGGER IF NOT EXISTS auditoria_no_update BEFORE UPDATE ON auditoria BEGIN SELECT RAISE(ABORT,'La auditoría es de solo anexado'); END");
                st.execute("CREATE TRIGGER IF NOT EXISTS auditoria_no_delete BEFORE DELETE ON auditoria BEGIN SELECT RAISE(ABORT,'La auditoría es de solo anexado'); END");
                st.execute("CREATE TABLE IF NOT EXISTS solicitudes_arco (id INTEGER PRIMARY KEY AUTOINCREMENT, fecha_solicitud TEXT NOT NULL, tipo TEXT NOT NULL CHECK(tipo IN ('ACCESO','RECTIFICACION','CANCELACION','OPOSICION')), paciente_codigo INTEGER, descripcion TEXT NOT NULL, estado TEXT NOT NULL CHECK(estado IN ('PENDIENTE','EN_REVISION','ATENDIDA','RECHAZADA')), registrado_por TEXT NOT NULL, fecha_cierre TEXT, respuesta TEXT, FOREIGN KEY(paciente_codigo) REFERENCES pacientes(codigo) ON DELETE SET NULL)");
                st.execute("CREATE INDEX IF NOT EXISTS idx_auditoria_fecha ON auditoria(fecha_hora)");
                st.execute("CREATE INDEX IF NOT EXISTS idx_arco_estado ON solicitudes_arco(estado,fecha_solicitud)");
                st.execute("PRAGMA user_version = "+VERSION_ESQUEMA);
            }
        }catch(Exception ex){throw new IllegalStateException("No se pudo inicializar o migrar la base de datos. No elimine el archivo original; revise la clave AES.",ex);}
    }

    private static boolean tablaExiste(Connection cn,String nombre)throws SQLException{
        try(PreparedStatement ps=cn.prepareStatement("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?")){ps.setString(1,nombre);try(ResultSet rs=ps.executeQuery()){return rs.next();}}
    }
    private static void migrarDatosAnteriores(Connection cn,CifradoDatos cifrado)throws SQLException{
        try(Statement st=cn.createStatement()){
            st.execute("ALTER TABLE pacientes RENAME TO pacientes_v1");
            if(tablaExiste(cn,"citas"))st.execute("ALTER TABLE citas RENAME TO citas_v1");
            if(tablaExiste(cn,"atenciones"))st.execute("ALTER TABLE atenciones RENAME TO atenciones_v1");
        }
        crearTablas(cn);
        try(Statement st=cn.createStatement();ResultSet rs=st.executeQuery("SELECT codigo,nombre,huella_dni,dni_enmascarado,edad,fecha_registro FROM pacientes_v1")){
            while(rs.next())try(PreparedStatement ps=cn.prepareStatement("INSERT INTO pacientes(codigo,nombre,huella_dni,dni_enmascarado,edad,fecha_registro) VALUES(?,?,?,?,?,?)")){
                ps.setInt(1,rs.getInt("codigo"));ps.setString(2,cifrado.cifrar("pacientes.nombre",rs.getString("nombre")));
                ps.setString(3,rs.getString("huella_dni"));ps.setString(4,rs.getString("dni_enmascarado"));ps.setInt(5,rs.getInt("edad"));ps.setString(6,rs.getString("fecha_registro"));ps.executeUpdate();
            }
        }
        if(tablaExiste(cn,"citas_v1"))try(Statement st=cn.createStatement();ResultSet rs=st.executeQuery("SELECT * FROM citas_v1")){
            while(rs.next())try(PreparedStatement ps=cn.prepareStatement("INSERT INTO citas(codigo,paciente_codigo,fecha_hora,estado,fecha_registro) VALUES(?,?,?,?,?)")){
                ps.setInt(1,rs.getInt("codigo"));ps.setInt(2,rs.getInt("paciente_codigo"));ps.setString(3,rs.getString("fecha_hora"));ps.setString(4,rs.getString("estado"));ps.setString(5,rs.getString("fecha_registro"));ps.executeUpdate();
            }
        }
        if(tablaExiste(cn,"atenciones_v1"))try(Statement st=cn.createStatement();ResultSet rs=st.executeQuery("SELECT * FROM atenciones_v1")){
            while(rs.next())try(PreparedStatement ps=cn.prepareStatement("INSERT INTO atenciones(codigo,paciente_codigo,fecha_hora,descripcion) VALUES(?,?,?,?)")){
                ps.setInt(1,rs.getInt("codigo"));ps.setInt(2,rs.getInt("paciente_codigo"));ps.setString(3,rs.getString("fecha_hora"));ps.setString(4,cifrado.cifrar("atenciones.descripcion",rs.getString("descripcion")));ps.executeUpdate();
            }
        }
        try(Statement st=cn.createStatement()){
            st.execute("DROP TABLE pacientes_v1");if(tablaExiste(cn,"citas_v1"))st.execute("DROP TABLE citas_v1");if(tablaExiste(cn,"atenciones_v1"))st.execute("DROP TABLE atenciones_v1");
        }
    }
    private static void crearTablas(Connection cn)throws SQLException{
        try(Statement st=cn.createStatement()){
            st.execute("CREATE TABLE IF NOT EXISTS pacientes (codigo INTEGER PRIMARY KEY CHECK(codigo>0), nombre TEXT NOT NULL, huella_dni TEXT NOT NULL UNIQUE, dni_enmascarado TEXT NOT NULL, edad INTEGER NOT NULL CHECK(edad BETWEEN 0 AND 120), fecha_registro TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
            st.execute("CREATE TABLE IF NOT EXISTS citas (codigo INTEGER PRIMARY KEY CHECK(codigo>0), paciente_codigo INTEGER NOT NULL, fecha_hora TEXT NOT NULL, estado TEXT NOT NULL CHECK(estado IN ('PENDIENTE','ATENDIDA','CANCELADA')), fecha_registro TEXT NOT NULL, FOREIGN KEY(paciente_codigo) REFERENCES pacientes(codigo) ON DELETE RESTRICT)");
            st.execute("CREATE TABLE IF NOT EXISTS atenciones (codigo INTEGER PRIMARY KEY CHECK(codigo>0), paciente_codigo INTEGER NOT NULL, fecha_hora TEXT NOT NULL, descripcion TEXT NOT NULL, FOREIGN KEY(paciente_codigo) REFERENCES pacientes(codigo) ON DELETE RESTRICT)");
        }
    }
}
