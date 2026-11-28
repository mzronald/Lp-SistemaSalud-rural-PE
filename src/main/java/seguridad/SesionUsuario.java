package seguridad;

import java.util.Objects;

/** Identidad autenticada de la sesión actual; nunca contiene la contraseña. */
public record SesionUsuario(int id, String usuario, RolUsuario rol) {
    public SesionUsuario {
        if (id <= 0) throw new IllegalArgumentException("Identificador de usuario inválido.");
        if (usuario == null || usuario.isBlank()) throw new IllegalArgumentException("Usuario inválido.");
        Objects.requireNonNull(rol, "El rol es obligatorio.");
    }

    public boolean esAdministrador() { return rol == RolUsuario.ADMINISTRADOR; }
    public boolean puedeModificarRegistros() { return rol == RolUsuario.ADMINISTRADOR || rol == RolUsuario.REGISTRADOR; }
    public void exigirAdministrador() {
        if (!esAdministrador()) throw new SecurityException("Esta operación requiere el rol ADMINISTRADOR.");
    }
    public void exigirEdicion() {
        if (!puedeModificarRegistros()) throw new SecurityException("Su rol solo permite consultar información.");
    }
}
