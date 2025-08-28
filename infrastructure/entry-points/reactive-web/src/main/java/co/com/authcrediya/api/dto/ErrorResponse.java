package co.com.authcrediya.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respuestas de error de la API
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    private String codigo;
    private String mensaje;
    private String detalle;
    private LocalDateTime timestamp;
    private String path;

    public static ErrorResponse of(String codigo, String mensaje, String detalle, String path) {
        return ErrorResponse.builder()
                .codigo(codigo)
                .mensaje(mensaje)
                .detalle(detalle)
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }
}
