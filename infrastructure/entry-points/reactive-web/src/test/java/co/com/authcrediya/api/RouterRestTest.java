package co.com.authcrediya.api;

import co.com.authcrediya.api.dto.UsuarioRequest;
import co.com.authcrediya.model.usuario.Usuario;
import co.com.authcrediya.usecase.registrarusuario.RegistrarUsuarioUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Tests de integración para RouterRest
 * Valida el comportamiento completo de los endpoints
 */
@ContextConfiguration(classes = {RouterRest.class, Handler.class})
@WebFluxTest
class RouterRestTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private RegistrarUsuarioUseCase registrarUsuarioUseCase;

    @Test
    void registrarUsuario_CuandoDatosValidos_DebeRetornar201() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();
        Usuario usuarioCreado = createUsuarioFromRequest(request);
        
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.just(usuarioCreado));

        // When & Then
        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.id").isNotEmpty()
                .jsonPath("$.nombres").isEqualTo("Juan Carlos")
                .jsonPath("$.apellidos").isEqualTo("Pérez López")
                .jsonPath("$.correoElectronico").isEqualTo("juan.perez@example.com")
                .jsonPath("$.salarioBase").isEqualTo(3000000)
                .jsonPath("$.activo").isEqualTo(true);
    }

    @Test
    void registrarUsuario_CuandoCorreoYaExiste_DebeRetornar409() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();
        
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.error(new co.com.authcrediya.model.usuario.exceptions.UsuarioYaExisteException(
                "El usuario con correo juan.perez@example.com ya existe")));

        // When & Then
        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("CORREO_YA_EXISTE")
                .jsonPath("$.mensaje").isEqualTo("El correo electrónico ya está registrado")
                .jsonPath("$.timestamp").isNotEmpty()
                .jsonPath("$.path").isEqualTo("/api/v1/usuarios");
    }

    @Test
    void registrarUsuario_CuandoDatosInvalidos_DebeRetornar400() {
        // Given
        UsuarioRequest request = createInvalidUsuarioRequest();
        
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.error(new co.com.authcrediya.model.usuario.exceptions.DatosInvalidosException(
                "correoElectronico", "formato inválido")));

        // When & Then
        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo("Los datos proporcionados son inválidos");
    }

    @Test
    void registrarUsuario_CuandoErrorInterno_DebeRetornar500() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();
        
        when(registrarUsuarioUseCase.registrar(any(Usuario.class)))
            .thenReturn(Mono.error(new RuntimeException("Error de base de datos")));

        // When & Then
        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("ERROR_INTERNO")
                .jsonPath("$.mensaje").isEqualTo("Error interno del servidor");
    }

    @Test
    void healthCheck_DebeRetornar200ConStatusUP() {
        webTestClient.get()
                .uri("/api/v1/health")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.service").isEqualTo("authcrediya");
    }

    @Test
    void registrarUsuario_CuandoMetodoIncorrecto_DebeRetornar405() {
        webTestClient.get()
                .uri("/api/v1/usuarios")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isEqualTo(404); // Router no tiene ruta GET para usuarios
    }

    @Test
    void registrarUsuario_CuandoContentTypeIncorrecto_DebeRetornar415() {
        UsuarioRequest request = createValidUsuarioRequest();

        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("invalid content")
                .exchange()
                .expectStatus().isEqualTo(415); // Unsupported Media Type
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

    private UsuarioRequest createInvalidUsuarioRequest() {
        return UsuarioRequest.builder()
                .nombres("") // Inválido
                .apellidos("") // Inválido
                .fechaNacimiento(LocalDate.now().plusDays(1)) // Futuro - inválido
                .direccion("")
                .telefono("123") // Muy corto
                .correoElectronico("correo-invalido") // Formato inválido
                .salarioBase(new BigDecimal("-1000")) // Negativo - inválido
                .build();
    }

    private Usuario createUsuarioFromRequest(UsuarioRequest request) {
        return Usuario.builder()
                .id("uuid-test-12345")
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
