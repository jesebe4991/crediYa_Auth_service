package co.com.authcrediya.model.usuario.exceptions;

public class DatosInvalidosException extends UsuarioException {
    
    public DatosInvalidosException(String campo, String razon) {
        super("Datos inválidos en el campo '" + campo + "': " + razon);
    }
    
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
