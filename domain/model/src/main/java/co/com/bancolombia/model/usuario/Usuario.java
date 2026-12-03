package co.com.bancolombia.model.usuario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo de dominio del usuario (solicitante).
 *
 * <p>Solo guarda los datos del usuario tal como los entiende el negocio,
 * sin anotaciones de JPA ni de la web. No tiene lógica:</p>
 * <ul>
 *     <li>Limpiar los datos lo hace {@link NormalizadorUsuario}.</li>
 *     <li>Validar los datos lo hace {@link ValidadorUsuario}.</li>
 * </ul>
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Usuario {

    private Long idUsuario;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String telefono;
    private String correoElectronico;
    private BigDecimal salarioBase;
    private Long idRol;
}
