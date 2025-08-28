package co.com.authcrediya.integration;

import co.com.authcrediya.api.dto.UsuarioRequest;
import co.com.authcrediya.model.usuario.Usuario;
import co.com.authcrediya.model.usuario.gateways.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Tests de integración para la API de usuarios
 * Valida el flujo completo desde el endpoint hasta el repositorio
 */
@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class UsuarioIntegrationTest {

    private static final String NOMBRES_TEST = "Juan Carlos";
    private static final String APELLIDOS_TEST = "Pérez López";
    private static final String CORREO_TEST = "juan.perez@integration.test";
    private static final String TELEFONO_TEST = "3001234567";
    private static final String DIRECCION_TEST = "Calle 123 # 45-67";
    private static final BigDecimal SALARIO_TEST = new BigDecimal("3000000");
    private static final LocalDate FECHA_NACIMIENTO_TEST = LocalDate.of(1990, 5, 15);

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void setUp() {
        // Configurar comportamiento por defecto del repository mock
        when(usuarioRepository.findByCorreoElectronico(any(String.class)))
                .thenReturn(Mono.empty());
        
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario usuario = invocation.getArgument(0);
                    return Mono.just(usuario.toBuilder()
                            .id("uuid-integration-test-" + System.currentTimeMillis())
                            .build());
                });
    }

    @Test
    void registrarUsuarioIntegrationTest_FlujoDeTrabajo() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();

        // When & Then - Test del flujo completo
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
                .jsonPath("$.nombres").isEqualTo(NOMBRES_TEST)
                .jsonPath("$.apellidos").isEqualTo(APELLIDOS_TEST)
                .jsonPath("$.correoElectronico").isEqualTo(CORREO_TEST)
                .jsonPath("$.telefono").isEqualTo(TELEFONO_TEST)
                .jsonPath("$.direccion").isEqualTo(DIRECCION_TEST)
                .jsonPath("$.salarioBase").isEqualTo(SALARIO_TEST.intValue())
                .jsonPath("$.fechaNacimiento").isEqualTo(FECHA_NACIMIENTO_TEST.toString())
                .jsonPath("$.activo").isEqualTo(true)
                .jsonPath("$.fechaCreacion").isNotEmpty()
                .jsonPath("$.fechaActualizacion").isNotEmpty();
    }

    @Test
    void registrarUsuarioIntegrationTest_CuandoCorreoYaExiste() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();
        Usuario usuarioExistente = createExistingUsuario();
        
        when(usuarioRepository.findByCorreoElectronico(CORREO_TEST))
                .thenReturn(Mono.just(usuarioExistente));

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
    void registrarUsuarioIntegrationTest_CuandoErrorEnRepositorio() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();
        
        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(Mono.error(new RuntimeException("Error de conexión a la base de datos")));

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
    void healthCheckIntegrationTest() {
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
    void validacionesDeSchemaIntegrationTest() {
        // Test con request con datos inválidos
        UsuarioRequest requestInvalido = UsuarioRequest.builder()
                .nombres("") // Vacío - inválido
                .apellidos("") // Vacío - inválido
                .correoElectronico("email-invalido") // Formato inválido
                .salarioBase(new BigDecimal("-1000")) // Negativo - inválido
                .build();

        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(requestInvalido)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void contentTypeValidationIntegrationTest() {
        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.TEXT_PLAIN)
                .bodyValue("contenido no válido")
                .exchange()
                .expectStatus().isEqualTo(415); // Unsupported Media Type
    }

    @Test
    void endpointNoExistenteIntegrationTest() {
        webTestClient.get()
                .uri("/api/v1/usuarios") // GET no está soportado en usuarios
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void cuerpoVacioIntegrationTest() {
        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isBadRequest();
    }

    // Helper methods
    private UsuarioRequest createValidUsuarioRequest() {
        return UsuarioRequest.builder()
                .nombres(NOMBRES_TEST)
                .apellidos(APELLIDOS_TEST)
                .fechaNacimiento(FECHA_NACIMIENTO_TEST)
                .direccion(DIRECCION_TEST)
                .telefono(TELEFONO_TEST)
                .correoElectronico(CORREO_TEST)
                .salarioBase(SALARIO_TEST)
                .build();
    }

    private Usuario createExistingUsuario() {
        return Usuario.builder()
                .id("uuid-existing-user")
                .nombres("Usuario")
                .apellidos("Existente")
                .correoElectronico(CORREO_TEST)
                .fechaCreacion(LocalDate.now().minusDays(10))
                .fechaActualizacion(LocalDate.now().minusDays(10))
                .activo(true)
                .build();
    }
}
