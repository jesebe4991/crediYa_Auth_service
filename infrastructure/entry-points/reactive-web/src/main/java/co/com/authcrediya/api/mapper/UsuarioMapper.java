package co.com.authcrediya.api.mapper;

import co.com.authcrediya.api.dto.UsuarioRequest;
import co.com.authcrediya.api.dto.UsuarioResponse;
import co.com.authcrediya.model.usuario.Usuario;

/**
 * Mapper para convertir entre DTOs y entidades de dominio
 */
public class UsuarioMapper {

    private UsuarioMapper() {
        // Utility class
    }

    /**
     * Convierte de DTO request a entidad de dominio
     */
    public static Usuario toDomain(UsuarioRequest request) {
        return Usuario.builder()
                .nombres(request.getNombres() != null ? request.getNombres().trim() : null)
                .apellidos(request.getApellidos() != null ? request.getApellidos().trim() : null)
                .fechaNacimiento(request.getFechaNacimiento())
                .direccion(request.getDireccion() != null ? request.getDireccion().trim() : null)
                .telefono(request.getTelefono() != null ? request.getTelefono().trim() : null)
                .correoElectronico(request.getCorreoElectronico() != null ? request.getCorreoElectronico().toLowerCase().trim() : null)
                .salarioBase(request.getSalarioBase())
                .build();
    }

    /**
     * Convierte de entidad de dominio a DTO response
     */
    public static UsuarioResponse toResponse(Usuario usuario) {
        return UsuarioResponse.builder()
                .id(usuario.getId())
                .nombres(usuario.getNombres())
                .apellidos(usuario.getApellidos())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .direccion(usuario.getDireccion())
                .telefono(usuario.getTelefono())
                .correoElectronico(usuario.getCorreoElectronico())
                .salarioBase(usuario.getSalarioBase())
                .fechaCreacion(usuario.getFechaCreacion())
                .fechaActualizacion(usuario.getFechaActualizacion())
                .activo(usuario.isActivo())
                .build();
    }
}
