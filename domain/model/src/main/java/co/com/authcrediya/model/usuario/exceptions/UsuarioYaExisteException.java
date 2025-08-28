package co.com.authcrediya.model.usuario.exceptions;

public class UsuarioYaExisteException extends UsuarioException {
    
    public UsuarioYaExisteException(String correoElectronico) {
        super("Ya existe un usuario registrado con el correo electrónico: " + correoElectronico);
    }
}
