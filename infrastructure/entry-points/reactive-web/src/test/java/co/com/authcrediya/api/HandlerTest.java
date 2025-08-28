package co.com.authcrediya.api;

import co.com.authcrediya.api.dto.UsuarioRequest;
import co.com.authcrediya.api.dto.UsuarioResponse;
import co.com.authcrediya.model.usuario.Usuario;
import co.com.authcrediya.model.usuario.exceptions.DatosInvalidosException;
import co.com.authcrediya.model.usuario.exceptions.UsuarioYaExisteException;
import co.com.authcrediya.usecase.registrarusuario.RegistrarUsuarioUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para Handler
 * Valida el comportamiento del handler sin dependencias externas
 */
@ExtendWith(MockitoExtension.class)
class HandlerTest {

    @Mock
    private RegistrarUsuarioUseCase registrarUsuarioUseCase;

    @Mock
    private ServerRequest serverRequest;

    private Handler handler;

    @BeforeEach
    void setUp() {
        handler = new Handler(registrarUsuarioUseCase);
    }

    @Test
    void registrarUsuario_CuandoEsExitoso_DebeRetornar201ConUsuario() {

        UsuarioRequest request = createValidUsuarioRequest();
        Usuario usuarioCreado = createUsuarioFromRequest(request);
        
        when(serverRequest.bodyToMono(UsuarioRequest.class))
            .thenReturn(Mono.just(request));
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.just(usuarioCreado));


        Mono<ServerResponse> result = handler.registrarUsuario(serverRequest);


        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.statusCode()).isEqualTo(HttpStatus.CREATED);
            })
            .verifyComplete();
    }

    @Test
    void registrarUsuario_CuandoCorreoYaExiste_DebeRetornar409Conflict() {

        UsuarioRequest request = createValidUsuarioRequest();
        
        when(serverRequest.bodyToMono(UsuarioRequest.class))
            .thenReturn(Mono.just(request));
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.error(new UsuarioYaExisteException(request.getCorreoElectronico())));


        Mono<ServerResponse> result = handler.registrarUsuario(serverRequest);


        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.statusCode()).isEqualTo(HttpStatus.CONFLICT);
            })
            .verifyComplete();
    }

    @Test
    void registrarUsuario_CuandoDatosInvalidos_DebeRetornar400BadRequest() {

        UsuarioRequest request = createValidUsuarioRequest();
        
        when(serverRequest.bodyToMono(UsuarioRequest.class))
            .thenReturn(Mono.just(request));
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.error(new DatosInvalidosException("correoElectronico", "formato inválido")));


        Mono<ServerResponse> result = handler.registrarUsuario(serverRequest);


        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            })
            .verifyComplete();
    }

    @Test
    void registrarUsuario_CuandoErrorGenerico_DebeRetornar500InternalServerError() {

        UsuarioRequest request = createValidUsuarioRequest();
        
        when(serverRequest.bodyToMono(UsuarioRequest.class))
            .thenReturn(Mono.just(request));
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.error(new RuntimeException("Error inesperado")));


        Mono<ServerResponse> result = handler.registrarUsuario(serverRequest);


        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.statusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            })
            .verifyComplete();
    }

    @Test
    void healthCheck_DebeRetornar200ConStatusUP() {

        Mono<ServerResponse> result = handler.healthCheck(serverRequest);


        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.statusCode()).isEqualTo(HttpStatus.OK);
            })
            .verifyComplete();
    }

    // Helper methods
    private UsuarioRequest createValidUsuarioRequest() {
        return UsuarioRequest.builder()
                .nombres("Juan Carlos")
                .apellidos("Pérez López")
                .fechaNacimiento(LocalDate.of(1990, 5, 15))
                .direccion("Calle 123 # 45-67")
                .telefono("3001234567")
                .correoElectronico("juan.perez@example.com")
                .salarioBase(new BigDecimal("3000000"))
                .build();
    }

    private Usuario createUsuarioFromRequest(UsuarioRequest request) {
        return Usuario.builder()
                .id("uuid-test")
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .fechaNacimiento(request.getFechaNacimiento())
                .direccion(request.getDireccion())
                .telefono(request.getTelefono())
                .correoElectronico(request.getCorreoElectronico())
                .salarioBase(request.getSalarioBase())
                .fechaCreacion(LocalDate.now())
                .fechaActualizacion(LocalDate.now())
                .activo(true)
                .build();
    }
}
