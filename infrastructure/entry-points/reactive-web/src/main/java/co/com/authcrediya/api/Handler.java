package co.com.authcrediya.api;

import co.com.authcrediya.api.dto.ErrorResponse;
import co.com.authcrediya.api.dto.UsuarioRequest;
import co.com.authcrediya.api.dto.UsuarioResponse;
import co.com.authcrediya.api.mapper.UsuarioMapper;
import co.com.authcrediya.model.usuario.exceptions.UsuarioYaExisteException;
import co.com.authcrediya.model.usuario.exceptions.DatosInvalidosException;
import co.com.authcrediya.usecase.registrarusuario.RegistrarUsuarioUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class Handler {

    private static final String API_USUARIOS_PATH = "/api/v1/usuarios";
    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;

    /**
     * Handler para registrar un nuevo usuario
     * POST /api/v1/usuarios
     */
    public Mono<ServerResponse> registrarUsuario(ServerRequest serverRequest) {
        log.info("Iniciando registro de usuario");
        
        return serverRequest.bodyToMono(UsuarioRequest.class)
                .doOnNext(request -> log.debug("Request recibido: {}", request.getCorreoElectronico()))
                .map(UsuarioMapper::toDomain)
                .flatMap(registrarUsuarioUseCase::registrar)
                .map(UsuarioMapper::toResponse)
                .flatMap(response -> {
                    log.info("Usuario registrado exitosamente con ID: {}", response.getId());
                    return ServerResponse.status(HttpStatus.CREATED)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(response);
                })
                .onErrorResume(this::handleError);
    }

    /**
     * Handler para verificar el estado de la aplicación
     * GET /api/v1/health
     */
    public Mono<ServerResponse> healthCheck(ServerRequest serverRequest) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"status\":\"UP\",\"service\":\"authcrediya\"}");
    }

    /**
     * Manejo centralizado de errores
     */
    private Mono<ServerResponse> handleError(Throwable error) {
        log.error("Error procesando request: {}", error.getMessage(), error);
        
        if (error instanceof UsuarioYaExisteException) {
            return ServerResponse.status(HttpStatus.CONFLICT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(ErrorResponse.of(
                            "CORREO_YA_EXISTE",
                            "El correo electrónico ya está registrado",
                            error.getMessage(),
                            API_USUARIOS_PATH
                    ));
        }
        
        if (error instanceof DatosInvalidosException) {
            return ServerResponse.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(ErrorResponse.of(
                            "DATOS_INVALIDOS",
                            "Los datos proporcionados son inválidos",
                            error.getMessage(),
                            API_USUARIOS_PATH
                    ));
        }
        
        // Error genérico
        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ErrorResponse.of(
                        "ERROR_INTERNO",
                        "Error interno del servidor",
                        "Ocurrió un error inesperado",
                        API_USUARIOS_PATH
                ));
    }
}
