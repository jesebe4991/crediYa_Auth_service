package co.com.authcrediya.usecase.registrarusuario;

import co.com.authcrediya.model.usuario.Usuario;
import co.com.authcrediya.model.usuario.UsuarioValidator;
import co.com.authcrediya.model.usuario.exceptions.UsuarioYaExisteException;
import co.com.authcrediya.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@RequiredArgsConstructor
public class RegistrarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;

    public Mono<Usuario> registrar(Usuario usuario) {
        return UsuarioValidator.validar(usuario)
                .flatMap(this::validarCorreoUnico)
                .map(this::prepararUsuario)
                .flatMap(usuarioRepository::guardar);
    }

    private Mono<Usuario> validarCorreoUnico(Usuario usuario) {
        return usuarioRepository.existePorCorreoElectronico(usuario.getCorreoElectronico())
                .flatMap(existe -> {
                    if (Boolean.TRUE.equals(existe)) {
                        return Mono.<Usuario>error(new UsuarioYaExisteException(usuario.getCorreoElectronico()));
                    }
                    return Mono.just(usuario);
                });
    }

    private Usuario prepararUsuario(Usuario usuario) {
        LocalDate ahora = LocalDate.now();
        return usuario.toBuilder()
                .id(UUID.randomUUID().toString())
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .activo(true)
                .build();
    }
}
