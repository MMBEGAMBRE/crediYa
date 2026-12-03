package co.com.bancolombia.usecase.registrarusuario;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.exceptions.RolNoEncontradoException;
import co.com.bancolombia.model.rol.gateways.RolRepository;
import co.com.bancolombia.model.usuario.NormalizadorUsuario;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.ValidadorUsuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;

/**
 * Caso de uso HU-01: registrar un nuevo usuario (solicitante).
 *
 * <p>Responsabilidad única: registrar al usuario. Delega en otras clases lo que no es registrar:</p>
 * <ul>
 *     <li>{@link NormalizadorUsuario}: limpia los datos (espacios y correo en minúsculas).</li>
 *     <li>{@link ValidadorUsuario}: revisa las reglas de negocio (obligatorios, formato, salario).</li>
 * </ul>
 */
@RequiredArgsConstructor
public class RegistrarUsuarioUseCase {

    static final String ROL_POR_DEFECTO = "CLIENTE";

    /** Verifica si un correo ya está registrado y guarda el usuario. */
    private final UsuarioRepository usuarioRepository;

    /** Busca el id del rol CLIENTE para asignárselo al nuevo usuario. */
    private final RolRepository rolRepository;

    public Usuario registrarUsuario(Usuario usuario) {
        // 1. Preparar los datos: limpiarlos y revisar que sean válidos.
        Usuario normalizado = NormalizadorUsuario.normalizar(usuario);
        ValidadorUsuario.validar(normalizado);

        // 2. El correo no puede estar registrado por otro usuario.
        if (usuarioRepository.existePorCorreoElectronico(normalizado.getCorreoElectronico())) {
            throw new CorreoYaRegistradoException(normalizado.getCorreoElectronico());
        }

        // 3. Todo usuario nuevo queda con el rol CLIENTE.
        Long idRolCliente = rolRepository.buscarIdPorNombre(ROL_POR_DEFECTO)
                .orElseThrow(() -> new RolNoEncontradoException(ROL_POR_DEFECTO));

        // 4. Guardar. El id lo genera la base de datos, por eso se envía en null.
        Usuario aGuardar = normalizado.toBuilder()
                .idUsuario(null)
                .idRol(idRolCliente)
                .build();

        return usuarioRepository.guardar(aGuardar);
    }
}
