package co.com.authcrediya.model.usuario.gateways;

import co.com.authcrediya.model.usuario.Usuario;
import reactor.core.publisher.Mono;

public interface UsuarioRepository {
    Mono<Usuario> guardar(Usuario usuario);

    Mono<Usuario> buscarPorCorreoElectronico(String correoElectronico);

    Mono<Usuario> buscarPorId(String id);

    Mono<Boolean> existePorCorreoElectronico(String correoElectronico);
}
