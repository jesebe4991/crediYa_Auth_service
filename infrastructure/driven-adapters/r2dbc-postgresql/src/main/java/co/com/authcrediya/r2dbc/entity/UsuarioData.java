package co.com.authcrediya.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad de datos para la tabla de usuarios en PostgreSQL
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Table("usuarios")
public class UsuarioData {
    
    @Id
    private String id;
    
    @Column("nombres")
    private String nombres;
    
    @Column("apellidos")
    private String apellidos;
    
    @Column("fecha_nacimiento")
    private LocalDate fechaNacimiento;
    
    @Column("direccion")
    private String direccion;
    
    @Column("telefono")
    private String telefono;
    
    @Column("correo_electronico")
    private String correoElectronico;
    
    @Column("salario_base")
    private BigDecimal salarioBase;
    
    @Column("fecha_creacion")
    private LocalDate fechaCreacion;
    
    @Column("fecha_actualizacion")
    private LocalDate fechaActualizacion;
    
    @Column("activo")
    private Boolean activo;
}
