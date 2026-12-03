package co.com.bancolombia.model.usuario;

import co.com.bancolombia.model.exceptions.DatosInvalidosException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Responsabilidad única: revisar que los datos del usuario cumplan las reglas de negocio.
 *
 * <p>Reglas que revisa:</p>
 * <ul>
 *     <li>El usuario no puede ser null.</li>
 *     <li>nombres, apellidos, correo_electronico y salario_base son obligatorios.</li>
 *     <li>El correo debe tener un formato válido (ejemplo: ana@crediya.com).</li>
 *     <li>El salario debe estar entre 0 y 15.000.000.</li>
 * </ul>
 *
 * <p>Junta todos los errores y los reporta en un solo mensaje, para que quien llama
 * a la API vea de una vez todo lo que debe corregir.</p>
 *
 * <p>No limpia los datos: eso lo hace {@link NormalizadorUsuario} antes de validar.</p>
 */
public final class ValidadorUsuario {

    static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");

    /** Algo antes de la @, algo después, un punto y al menos dos letras al final. */
    private static final Pattern FORMATO_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidadorUsuario() {
        // Clase de utilidad: no se crean instancias, se usan sus métodos estáticos.
    }

    /**
     * Revisa todas las reglas del usuario.
     *
     * @param usuario usuario ya normalizado
     * @throws DatosInvalidosException si el usuario es null o algún dato no cumple las reglas
     */
    public static void validar(Usuario usuario) {
        if (usuario == null) {
            throw new DatosInvalidosException("Los datos del usuario son obligatorios");
        }

        List<String> errores = new ArrayList<>();

        validarNombres(usuario, errores);
        validarCorreo(usuario.getCorreoElectronico(), errores);
        validarSalario(usuario.getSalarioBase(), errores);

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(String.join("; ", errores));
        }
    }

    private static void validarNombres(Usuario usuario, List<String> errores) {
        if (estaVacio(usuario.getNombres())) {
            errores.add("nombres es obligatorio");
        }
        if (estaVacio(usuario.getApellidos())) {
            errores.add("apellidos es obligatorio");
        }
    }

    private static void validarCorreo(String correo, List<String> errores) {
        if (estaVacio(correo)) {
            errores.add("correo_electronico es obligatorio");
        } else if (!FORMATO_CORREO.matcher(correo).matches()) {
            errores.add("correo_electronico no tiene un formato válido");
        }
    }

    private static void validarSalario(BigDecimal salario, List<String> errores) {
        if (salario == null) {
            errores.add("salario_base es obligatorio");
        } else if (salario.compareTo(SALARIO_MINIMO) < 0 || salario.compareTo(SALARIO_MAXIMO) > 0) {
            errores.add("salario_base debe estar entre 0 y 15000000");
        }
    }

    /** Un texto está vacío si es null o solo tiene espacios. */
    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
