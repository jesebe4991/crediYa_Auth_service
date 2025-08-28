package co.com.authcrediya.model.usuario;

import co.com.authcrediya.model.usuario.exceptions.DatosInvalidosException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.regex.Pattern;


public class UsuarioValidator {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    private static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    private static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    
    public static Mono<Usuario> validar(Usuario usuario) {
        return Mono.fromCallable(() -> {
            validarNombres(usuario.getNombres());
            validarApellidos(usuario.getApellidos());
            validarCorreoElectronico(usuario.getCorreoElectronico());
            validarSalarioBase(usuario.getSalarioBase());
            return usuario;
        });
    }
    
    private static void validarNombres(String nombres) {
        if (nombres == null || nombres.trim().isEmpty()) {
            throw new DatosInvalidosException("nombres", "son obligatorios");
        }
    }
    
    private static void validarApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new DatosInvalidosException("apellidos", "son obligatorios");
        }
    }
    
    private static void validarCorreoElectronico(String correoElectronico) {
        if (correoElectronico == null || correoElectronico.trim().isEmpty()) {
            throw new DatosInvalidosException("correoElectronico", "es obligatorio");
        }
        
        if (!EMAIL_PATTERN.matcher(correoElectronico).matches()) {
            throw new DatosInvalidosException("correoElectronico", "formato inválido");
        }
    }
    
    private static void validarSalarioBase(BigDecimal salarioBase) {
        if (salarioBase == null) {
            throw new DatosInvalidosException("salarioBase", "es obligatorio");
        }
        
        if (salarioBase.compareTo(SALARIO_MINIMO) < 0 || salarioBase.compareTo(SALARIO_MAXIMO) > 0) {
            throw new DatosInvalidosException("salarioBase", 
                "debe estar entre " + SALARIO_MINIMO + " y " + SALARIO_MAXIMO);
        }
    }
}
