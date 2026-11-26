package co.com.bancolombia.usecase.registrarusuario;

import co.com.bancolombia.model.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.exceptions.RolNoEncontradoException;
import co.com.bancolombia.model.rol.gateways.RolRepository;
import co.com.bancolombia.model.usuario.NormalizadorUsuario;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;

/**
 * Caso de uso HU-01: registrar un nuevo usuario (solicitante).
 * Su única responsabilidad es coordinar el registro: pide al usuario que se normalice y valide,
 * verifica que el correo no exista, le asigna el rol CLIENTE y lo guarda.
 */
@RequiredArgsConstructor
public class RegistrarUsuarioUseCase {

    static final String ROL_POR_DEFECTO = "CLIENTE";

    /** Verifica si un correo ya está registrado y guarda el usuario. */
    private final UsuarioRepository usuarioRepository;

    /** Busca el id del rol CLIENTE para asignárselo al nuevo usuario. */
    private final RolRepository rolRepository;

    public Usuario registrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new DatosInvalidosException("Los datos del usuario son obligatorios");
        }

        Usuario normalizado = NormalizadorUsuario.normalizar(usuario);
        normalizado.validar();

        if (usuarioRepository.existePorCorreoElectronico(normalizado.getCorreoElectronico())) {
            throw new CorreoYaRegistradoException(normalizado.getCorreoElectronico());
        }

        Long idRolCliente = rolRepository.buscarIdPorNombre(ROL_POR_DEFECTO)
                .orElseThrow(() -> new RolNoEncontradoException(ROL_POR_DEFECTO));

        Usuario aGuardar = normalizado.toBuilder()
                .idUsuario(null)
                .idRol(idRolCliente)
                .build();

        return usuarioRepository.guardar(aGuardar);
    }
}
