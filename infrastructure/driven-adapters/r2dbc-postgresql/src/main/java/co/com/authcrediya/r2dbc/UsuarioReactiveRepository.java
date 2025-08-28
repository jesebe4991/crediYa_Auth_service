package co.com.authcrediya.r2dbc;

import co.com.authcrediya.r2dbc.entity.UsuarioData;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;


public interface UsuarioReactiveRepository extends ReactiveCrudRepository<UsuarioData, String>, ReactiveQueryByExampleExecutor<UsuarioData> {

    Mono<UsuarioData> findByCorreoElectronico(String correoElectronico);

    Mono<Boolean> existsByCorreoElectronico(String correoElectronico);
}
