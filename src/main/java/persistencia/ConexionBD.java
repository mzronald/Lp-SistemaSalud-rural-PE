package persistencia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Crea conexiones SQLite y activa las claves foráneas en cada conexión. */
public final class ConexionBD {
    private final String url;
    private final Path archivo;

    public ConexionBD(Path archivo) {
        try {
            Path absoluto = archivo.toAbsolutePath();
            Files.createDirectories(absoluto.getParent());
            this.archivo = absoluto;
            this.url = "jdbc:sqlite:" + absoluto;
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo preparar la carpeta de la base de datos.", ex);
        }
    }

    public Path getArchivo() { return archivo; }

    public Connection abrir() throws SQLException {
        Connection conexion = DriverManager.getConnection(url);
        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
        }
        return conexion;
    }
}
