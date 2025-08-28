package co.com.authcrediya.r2dbc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

/**
 * Configuración para R2DBC
 */
@Configuration
@EnableR2dbcRepositories(basePackages = "co.com.authcrediya.r2dbc")
public class R2dbcConfig {
    
    // La configuración de conexión ya está en application.yaml
    // Esta clase solo es para habilitar los repositorios R2DBC
}
