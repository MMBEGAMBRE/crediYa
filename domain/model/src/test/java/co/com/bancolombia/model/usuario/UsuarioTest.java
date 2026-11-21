package co.com.bancolombia.model.usuario;

import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioTest {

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

    // ---------- normalizado() ----------

    @Test
    void normalizadoQuitaEspaciosYPasaElCorreoAMinusculas() {
        Usuario conEspacios = usuarioValido.toBuilder()
                .nombres("  Ana Maria  ")
                .apellidos(" Perez Gomez ")
                .direccion(" Calle 10 # 20-30 ")
                .telefono(" 3001234567 ")
                .correoElectronico("  Ana.Perez@CrediYa.COM ")
                .build();

        Usuario normalizado = conEspacios.normalizado();

        assertEquals("Ana Maria", normalizado.getNombres());
        assertEquals("Perez Gomez", normalizado.getApellidos());
        assertEquals("Calle 10 # 20-30", normalizado.getDireccion());
        assertEquals("3001234567", normalizado.getTelefono());
        assertEquals("ana.perez@crediya.com", normalizado.getCorreoElectronico());
    }

    @Test
    void normalizadoConservaLosNulos() {
        Usuario conNulos = Usuario.builder().build();

        Usuario normalizado = conNulos.normalizado();

        assertNull(normalizado.getNombres());
        assertNull(normalizado.getCorreoElectronico());
        assertNull(normalizado.getTelefono());
    }

    @Test
    void normalizadoNoModificaElOriginal() {
        Usuario original = usuarioValido.toBuilder().correoElectronico(" ANA@CREDIYA.COM ").build();

        original.normalizado();

        assertEquals(" ANA@CREDIYA.COM ", original.getCorreoElectronico());
    }

    // ---------- validar() ----------

    @Test
    void validarAceptaUnUsuarioValido() {
        assertDoesNotThrow(() -> usuarioValido.validar());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "15000000", "0.01", "14999999.99"})
    void validarAceptaSalariosDentroDelRangoIncluyendoLimites(String salario) {
        Usuario usuario = usuarioValido.toBuilder().salarioBase(new BigDecimal(salario)).build();

        assertDoesNotThrow(usuario::validar);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1", "15000000.01", "20000000"})
    void validarRechazaSalarioFueraDeRango(String salario) {
        Usuario usuario = usuarioValido.toBuilder().salarioBase(new BigDecimal(salario)).build();

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class, usuario::validar);

        assertTrue(ex.getMessage().contains("salario_base debe estar entre 0 y 15000000"));
    }

    @Test
    void validarReportaTodosLosCamposObligatoriosVacios() {
        Usuario vacio = Usuario.builder()
                .nombres("")
                .apellidos("   ")
                .correoElectronico(null)
                .salarioBase(null)
                .build();

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class, vacio::validar);

        assertTrue(ex.getMessage().contains("nombres es obligatorio"));
        assertTrue(ex.getMessage().contains("apellidos es obligatorio"));
        assertTrue(ex.getMessage().contains("correo_electronico es obligatorio"));
        assertTrue(ex.getMessage().contains("salario_base es obligatorio"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"no-es-correo", "ana@", "@crediya.com", "ana@crediya", "ana perez@crediya.com"})
    void validarRechazaCorreoConFormatoInvalido(String correo) {
        Usuario usuario = usuarioValido.toBuilder().correoElectronico(correo).build();

        DatosInvalidosException ex = assertThrows(DatosInvalidosException.class, usuario::validar);

        assertTrue(ex.getMessage().contains("correo_electronico no tiene un formato válido"));
    }
}
