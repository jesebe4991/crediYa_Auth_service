package co.com.authcrediya.api.mapper;

import co.com.authcrediya.api.dto.UsuarioRequest;
import co.com.authcrediya.api.dto.UsuarioResponse;
import co.com.authcrediya.model.usuario.Usuario;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios para UsuarioMapper
 * Valida las transformaciones entre DTOs y entidades del dominio
 */
class UsuarioMapperTest {

    // Constantes para evitar duplicación
    private static final String NOMBRES_TEST = "Juan Carlos";
    private static final String APELLIDOS_TEST = "Pérez López";
    private static final String DIRECCION_TEST = "Calle 123 # 45-67";
    private static final String TELEFONO_TEST = "3001234567";
    private static final String CORREO_TEST = "juan.perez@example.com";
    private static final String SALARIO_TEST = "3000000";
    private static final LocalDate FECHA_NACIMIENTO_TEST = LocalDate.of(1990, 5, 15);
    
    private static final String NOMBRES_SIMPLE = "Juan";
    private static final String APELLIDOS_SIMPLE = "Pérez";
    private static final String CORREO_SIMPLE = "juan@example.com";
    private static final String UUID_TEST = "uuid-123";
    private static final String UUID_COMPLETE = "uuid-test-12345";

    @Test
    void toDomainCuandoRequestValidoDebeMapearCorrectamente() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();

        // When
        Usuario usuario = UsuarioMapper.toDomain(request);

        // Then
        assertThat(usuario).isNotNull();
        assertThat(usuario.getNombres()).isEqualTo(NOMBRES_TEST);
        assertThat(usuario.getApellidos()).isEqualTo(APELLIDOS_TEST);
        assertThat(usuario.getFechaNacimiento()).isEqualTo(FECHA_NACIMIENTO_TEST);
        assertThat(usuario.getDireccion()).isEqualTo(DIRECCION_TEST);
        assertThat(usuario.getTelefono()).isEqualTo(TELEFONO_TEST);
        assertThat(usuario.getCorreoElectronico()).isEqualTo(CORREO_TEST.toLowerCase());
        assertThat(usuario.getSalarioBase()).isEqualTo(new BigDecimal(SALARIO_TEST));
        
        // Verificar que no se asignan campos de dominio (ID, fechas, estado)
        assertThat(usuario.getId()).isNull();
        assertThat(usuario.getFechaCreacion()).isNull();
        assertThat(usuario.getFechaActualizacion()).isNull();
        // boolean primitivo tiene valor por defecto false
        assertThat(usuario.isActivo()).isFalse();
    }

    @Test
    void toDomainCuandoRequestConCamposNulosDebePermitirNulos() {
        // Given
        UsuarioRequest request = UsuarioRequest.builder()
                .nombres(NOMBRES_SIMPLE)
                .apellidos(APELLIDOS_SIMPLE)
                .correoElectronico(CORREO_SIMPLE)
                // Otros campos nulos/vacíos
                .build();

        // When
        Usuario usuario = UsuarioMapper.toDomain(request);

        // Then
        assertThat(usuario).isNotNull();
        assertThat(usuario.getNombres()).isEqualTo(NOMBRES_SIMPLE);
        assertThat(usuario.getApellidos()).isEqualTo(APELLIDOS_SIMPLE);
        assertThat(usuario.getCorreoElectronico()).isEqualTo(CORREO_SIMPLE.toLowerCase());
        assertThat(usuario.getFechaNacimiento()).isNull();
        assertThat(usuario.getDireccion()).isNull();
        assertThat(usuario.getTelefono()).isNull();
        assertThat(usuario.getSalarioBase()).isNull();
    }

    @Test
    void toResponseCuandoUsuarioCompletoDebeMapearCorrectamente() {
        // Given
        Usuario usuario = createCompleteUsuario();

        // When
        UsuarioResponse response = UsuarioMapper.toResponse(usuario);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(UUID_COMPLETE);
        assertThat(response.getNombres()).isEqualTo(NOMBRES_TEST);
        assertThat(response.getApellidos()).isEqualTo(APELLIDOS_TEST);
        assertThat(response.getFechaNacimiento()).isEqualTo(FECHA_NACIMIENTO_TEST);
        assertThat(response.getDireccion()).isEqualTo(DIRECCION_TEST);
        assertThat(response.getTelefono()).isEqualTo(TELEFONO_TEST);
        assertThat(response.getCorreoElectronico()).isEqualTo(CORREO_TEST);
        assertThat(response.getSalarioBase()).isEqualTo(new BigDecimal(SALARIO_TEST));
        assertThat(response.getFechaCreacion()).isEqualTo(LocalDate.of(2024, 1, 15));
        assertThat(response.getFechaActualizacion()).isEqualTo(LocalDate.of(2024, 1, 15));
        assertThat(response.isActivo()).isTrue();
    }

    @Test
    void toResponseCuandoUsuarioConCamposNulosDebePermitirNulos() {
        // Given
        Usuario usuario = Usuario.builder()
                .id(UUID_TEST)
                .nombres(NOMBRES_SIMPLE)
                .apellidos(APELLIDOS_SIMPLE)
                .correoElectronico(CORREO_SIMPLE)
                .activo(true)
                // Otros campos nulos
                .build();

        // When
        UsuarioResponse response = UsuarioMapper.toResponse(usuario);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(UUID_TEST);
        assertThat(response.getNombres()).isEqualTo(NOMBRES_SIMPLE);
        assertThat(response.getApellidos()).isEqualTo(APELLIDOS_SIMPLE);
        assertThat(response.getCorreoElectronico()).isEqualTo(CORREO_SIMPLE);
        assertThat(response.isActivo()).isTrue();
        assertThat(response.getFechaNacimiento()).isNull();
        assertThat(response.getDireccion()).isNull();
        assertThat(response.getTelefono()).isNull();
        assertThat(response.getSalarioBase()).isNull();
        assertThat(response.getFechaCreacion()).isNull();
        assertThat(response.getFechaActualizacion()).isNull();
    }

    @Test
    void toResponseCuandoUsuarioInactivoDebeMandarCampoActivoCorrectamente() {
        // Given
        Usuario usuario = Usuario.builder()
                .id(UUID_TEST)
                .nombres("Usuario")
                .apellidos("Inactivo")
                .correoElectronico("inactivo@example.com")
                .activo(false)
                .build();

        // When
        UsuarioResponse response = UsuarioMapper.toResponse(usuario);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.isActivo()).isFalse();
    }

    @Test
    void transformacionCompletaIdaYVueltaDebeSerConsistente() {
        // Given
        UsuarioRequest request = createValidUsuarioRequest();

        // When - Transformación ida
        Usuario usuario = UsuarioMapper.toDomain(request);
        
        // Simular lo que haría el UseCase
        Usuario usuarioConDatosDeDominio = usuario.toBuilder()
                .id("uuid-generated-12345")
                .fechaCreacion(LocalDate.now())
                .fechaActualizacion(LocalDate.now())
                .activo(true)
                .build();
        
        // Transformación vuelta
        UsuarioResponse response = UsuarioMapper.toResponse(usuarioConDatosDeDominio);

        // Then
        assertThat(response.getNombres()).isEqualTo(request.getNombres());
        assertThat(response.getApellidos()).isEqualTo(request.getApellidos());
        assertThat(response.getFechaNacimiento()).isEqualTo(request.getFechaNacimiento());
        assertThat(response.getDireccion()).isEqualTo(request.getDireccion());
        assertThat(response.getTelefono()).isEqualTo(request.getTelefono());
        assertThat(response.getCorreoElectronico()).isEqualTo(request.getCorreoElectronico().toLowerCase());
        assertThat(response.getSalarioBase()).isEqualTo(request.getSalarioBase());
        
        // Verificar que los campos de dominio están presentes
        assertThat(response.getId()).isEqualTo("uuid-generated-12345");
        assertThat(response.isActivo()).isTrue();
        assertThat(response.getFechaCreacion()).isNotNull();
        assertThat(response.getFechaActualizacion()).isNotNull();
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
                .salarioBase(new BigDecimal(SALARIO_TEST))
                .build();
    }

    private Usuario createCompleteUsuario() {
        return Usuario.builder()
                .id(UUID_COMPLETE)
                .nombres(NOMBRES_TEST)
                .apellidos(APELLIDOS_TEST)
                .fechaNacimiento(FECHA_NACIMIENTO_TEST)
                .direccion(DIRECCION_TEST)
                .telefono(TELEFONO_TEST)
                .correoElectronico(CORREO_TEST)
                .salarioBase(new BigDecimal(SALARIO_TEST))
                .fechaCreacion(LocalDate.of(2024, 1, 15))
                .fechaActualizacion(LocalDate.of(2024, 1, 15))
                .activo(true)
                .build();
    }
}
