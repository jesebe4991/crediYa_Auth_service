package co.com.authcrediya.r2dbc;

import co.com.authcrediya.model.usuario.Usuario;
import co.com.authcrediya.model.usuario.gateways.UsuarioRepository;
import co.com.authcrediya.r2dbc.entity.UsuarioData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Adapter que implementa el gateway UsuarioRepository usando R2DBC PostgreSQL
 */
@Repository
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private static final Logger log = LoggerFactory.getLogger(UsuarioRepositoryAdapter.class);
    
    private final UsuarioReactiveRepository repository;
    private final R2dbcEntityTemplate entityTemplate;

    public UsuarioRepositoryAdapter(UsuarioReactiveRepository repository, R2dbcEntityTemplate entityTemplate) {
        this.repository = repository;
        this.entityTemplate = entityTemplate;
    }

    /**
     * Convierte de entidad de datos a entidad de dominio
     */
    private Usuario toDomain(UsuarioData usuarioData) {
        return Usuario.builder()
                .id(usuarioData.getId())
                .nombres(usuarioData.getNombres())
                .apellidos(usuarioData.getApellidos())
                .fechaNacimiento(usuarioData.getFechaNacimiento())
                .direccion(usuarioData.getDireccion())
                .telefono(usuarioData.getTelefono())
                .correoElectronico(usuarioData.getCorreoElectronico())
                .salarioBase(usuarioData.getSalarioBase())
                .fechaCreacion(usuarioData.getFechaCreacion())
                .fechaActualizacion(usuarioData.getFechaActualizacion())
                .activo(usuarioData.getActivo())
                .build();
    }

    @Override
    public Mono<Usuario> guardar(Usuario usuario) {
        log.debug("Guardando usuario con correo: {}", usuario.getCorreoElectronico());
        
        // Generar ID si no existe
        String usuarioId = usuario.getId() != null ? usuario.getId() : java.util.UUID.randomUUID().toString();
        
        UsuarioData usuarioData = UsuarioData.builder()
                .id(usuarioId)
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
        
        // Usar entityTemplate.insert() en lugar de repository.save() para forzar INSERT
        return entityTemplate.insert(usuarioData)
                .map(this::toDomain)
                .doOnSuccess(usuarioGuardado -> 
                    log.info("Usuario guardado exitosamente con ID: {}", usuarioGuardado.getId()))
                .doOnError(error -> 
                    log.error("Error al guardar usuario: {}", error.getMessage()));
    }

    @Override
    public Mono<Usuario> buscarPorCorreoElectronico(String correoElectronico) {
        log.debug("Buscando usuario por correo: {}", correoElectronico);
        return repository.findByCorreoElectronico(correoElectronico)
                .map(this::toDomain)
                .doOnNext(usuario -> log.debug("Usuario encontrado: {}", usuario.getId()))
                .doOnError(error -> log.error("Error al buscar usuario por correo: {}", error.getMessage()));
    }

    @Override
    public Mono<Usuario> buscarPorId(String id) {
        log.debug("Buscando usuario por ID: {}", id);
        return repository.findById(id)
                .map(this::toDomain)
                .doOnNext(usuario -> log.debug("Usuario encontrado por ID: {}", usuario.getId()))
                .doOnError(error -> log.error("Error al buscar usuario por ID: {}", error.getMessage()));
    }

    @Override
    public Mono<Boolean> existePorCorreoElectronico(String correoElectronico) {
        log.debug("Verificando existencia de usuario con correo: {}", correoElectronico);
        return repository.existsByCorreoElectronico(correoElectronico)
                .doOnNext(existe -> log.debug("Usuario existe: {}", existe))
                .doOnError(error -> log.error("Error al verificar existencia de usuario: {}", error.getMessage()));
    }
}
