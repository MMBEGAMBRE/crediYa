package co.com.bancolombia.model.usuario;

import java.util.Locale;

/**
 * Responsabilidad única: limpiar los datos del usuario antes de usarlos.
 *
 * <p>Quita los espacios sobrantes al inicio y al final de los textos y pasa el correo
 * a minúsculas. Así "  Ana@Mail.com " y "ana@mail.com" se tratan como el mismo correo
 * y no se puede registrar dos veces.</p>
 *
 * <p>No valida nada: solo limpia. Validar es tarea de {@link ValidadorUsuario}.</p>
 */
public final class NormalizadorUsuario {

    private NormalizadorUsuario() {
        // Clase de utilidad: no se crean instancias, se usan sus métodos estáticos.
    }

    /**
     * Devuelve una copia del usuario con los datos limpios.
     * El usuario original no se modifica.
     *
     * @param usuario usuario tal como llegó en la petición (puede ser null)
     * @return una copia normalizada, o null si el usuario es null
     */
    public static Usuario normalizar(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        return usuario.toBuilder()
                .nombres(quitarEspacios(usuario.getNombres()))
                .apellidos(quitarEspacios(usuario.getApellidos()))
                .direccion(quitarEspacios(usuario.getDireccion()))
                .telefono(quitarEspacios(usuario.getTelefono()))
                .correoElectronico(normalizarCorreo(usuario.getCorreoElectronico()))
                .build();
    }

    /** Quita espacios y pasa a minúsculas: "  Ana@Mail.COM " -> "ana@mail.com". */
    private static String normalizarCorreo(String correo) {
        String sinEspacios = quitarEspacios(correo);
        return sinEspacios == null ? null : sinEspacios.toLowerCase(Locale.ROOT);
    }

    /** Quita los espacios del inicio y del final. Si el valor es null, lo deja en null. */
    private static String quitarEspacios(String valor) {
        return valor == null ? null : valor.trim();
    }
}
