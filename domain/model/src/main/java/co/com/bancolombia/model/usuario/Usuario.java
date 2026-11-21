package co.com.bancolombia.model.usuario;

import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Modelo de dominio del usuario (solicitante).
 * Representa al usuario tal como lo entiende el negocio, sin anotaciones de JPA ni de la web.
 * Es dueño de sus propias reglas: cómo se normalizan sus datos y cuándo son válidos.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Usuario {

    static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    private static final Pattern FORMATO_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Long idUsuario;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String telefono;
    private String correoElectronico;
    private BigDecimal salarioBase;
    private Long idRol;

    /**
     * Devuelve una copia sin espacios sobrantes y con el correo en minúsculas,
     * para que "Ana@Mail.com " y "ana@mail.com" se consideren el mismo correo.
     * No modifica el usuario original.
     */
    public Usuario normalizado() {
        String correo = recortar(correoElectronico);
        return toBuilder()
                .nombres(recortar(nombres))
                .apellidos(recortar(apellidos))
                .direccion(recortar(direccion))
                .telefono(recortar(telefono))
                .correoElectronico(correo == null ? null : correo.toLowerCase(Locale.ROOT))
                .build();
    }

    /**
     * Verifica las reglas de negocio del usuario y reporta todos los errores juntos.
     *
     * @throws DatosInvalidosException si algún dato no cumple las reglas
     */
    public void validar() {
        List<String> errores = new ArrayList<>();

        if (estaVacio(nombres)) {
            errores.add("nombres es obligatorio");
        }
        if (estaVacio(apellidos)) {
            errores.add("apellidos es obligatorio");
        }

        if (estaVacio(correoElectronico)) {
            errores.add("correo_electronico es obligatorio");
        } else if (!FORMATO_CORREO.matcher(correoElectronico).matches()) {
            errores.add("correo_electronico no tiene un formato válido");
        }

        if (salarioBase == null) {
            errores.add("salario_base es obligatorio");
        } else if (salarioBase.compareTo(SALARIO_MINIMO) < 0 || salarioBase.compareTo(SALARIO_MAXIMO) > 0) {
            errores.add("salario_base debe estar entre 0 y 15000000");
        }

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(String.join("; ", errores));
        }
    }

    private static String recortar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
