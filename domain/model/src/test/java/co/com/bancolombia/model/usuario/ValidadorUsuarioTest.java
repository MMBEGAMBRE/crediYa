package co.com.bancolombia.model.usuario;

import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorUsuarioTest {

    private Usuario usuarioValido;

    @BeforeEach
    void setUp() {
        usuarioValido = Usuario.builder()
                .nombres("Ana Maria")
                .apellidos("Perez Gomez")
                .fechaNacimiento(LocalDate.of(1995, 4, 12))
                .direccion("Calle 10 # 20-30")
                .telefono("3001234567")
                .correoElectronico("ana.perez@crediya.com")
                .salarioBase(new BigDecimal("3500000"))
                .build();
    }

    @Test
    void aceptaUnUsuarioValido() {
        assertDoesNotThrow(() -> ValidadorUsuario.validar(usuarioValido));
    }

    @Test
    void rechazaUsuarioNulo() {
        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class,
                () -> ValidadorUsuario.validar(null));

        assertTrue(ex.getMessage().contains("Los datos del usuario son obligatorios"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "15000000", "0.01", "14999999.99"})
    void aceptaSalariosDentroDelRangoIncluyendoLimites(String salario) {
        Usuario usuario = usuarioValido.toBuilder().salarioBase(new BigDecimal(salario)).build();

        assertDoesNotThrow(() -> ValidadorUsuario.validar(usuario));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1", "15000000.01", "20000000"})
    void rechazaSalarioFueraDeRango(String salario) {
        Usuario usuario = usuarioValido.toBuilder().salarioBase(new BigDecimal(salario)).build();

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class,
                () -> ValidadorUsuario.validar(usuario));

        assertTrue(ex.getMessage().contains("salario_base debe estar entre 0 y 15000000"));
    }

    @Test
    void reportaTodosLosCamposObligatoriosVacios() {
        Usuario vacio = Usuario.builder()
                .nombres("")
                .apellidos("   ")
                .correoElectronico(null)
                .salarioBase(null)
                .build();

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class,
                () -> ValidadorUsuario.validar(vacio));

        assertTrue(ex.getMessage().contains("nombres es obligatorio"));
        assertTrue(ex.getMessage().contains("apellidos es obligatorio"));
        assertTrue(ex.getMessage().contains("correo_electronico es obligatorio"));
        assertTrue(ex.getMessage().contains("salario_base es obligatorio"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"no-es-correo", "ana@", "@crediya.com", "ana@crediya", "ana perez@crediya.com"})
    void rechazaCorreoConFormatoInvalido(String correo) {
        Usuario usuario = usuarioValido.toBuilder().correoElectronico(correo).build();

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class,
                () -> ValidadorUsuario.validar(usuario));

        assertTrue(ex.getMessage().contains("correo_electronico no tiene un formato válido"));
    }
}
