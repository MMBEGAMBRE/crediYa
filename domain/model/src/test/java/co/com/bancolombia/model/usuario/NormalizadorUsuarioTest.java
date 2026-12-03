package co.com.bancolombia.model.usuario;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NormalizadorUsuarioTest {

    @Test
    void quitaEspaciosYPasaElCorreoAMinusculas() {
        Usuario conEspacios = Usuario.builder()
                .nombres("  Ana Maria  ")
                .apellidos(" Perez Gomez ")
                .fechaNacimiento(LocalDate.of(1995, 4, 12))
                .direccion(" Calle 10 # 20-30 ")
                .telefono(" 3001234567 ")
                .correoElectronico("  Ana.Perez@CrediYa.COM ")
                .salarioBase(new BigDecimal("3500000"))
                .build();

        Usuario normalizado = NormalizadorUsuario.normalizar(conEspacios);

        assertEquals("Ana Maria", normalizado.getNombres());
        assertEquals("Perez Gomez", normalizado.getApellidos());
        assertEquals("Calle 10 # 20-30", normalizado.getDireccion());
        assertEquals("3001234567", normalizado.getTelefono());
        assertEquals("ana.perez@crediya.com", normalizado.getCorreoElectronico());
    }

    @Test
    void conservaLosCamposNulos() {
        Usuario conNulos = Usuario.builder().build();

        Usuario normalizado = NormalizadorUsuario.normalizar(conNulos);

        assertNull(normalizado.getNombres());
        assertNull(normalizado.getCorreoElectronico());
        assertNull(normalizado.getTelefono());
    }

    @Test
    void devuelveNullSiElUsuarioEsNull() {
        assertNull(NormalizadorUsuario.normalizar(null));
    }

    @Test
    void noModificaElUsuarioOriginal() {
        Usuario original = Usuario.builder().correoElectronico(" ANA@CREDIYA.COM ").build();

        NormalizadorUsuario.normalizar(original);

        assertEquals(" ANA@CREDIYA.COM ", original.getCorreoElectronico());
    }
}
