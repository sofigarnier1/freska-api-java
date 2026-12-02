package ar.freska.api.errores;

public class ReglaDeNegocioException extends RuntimeException {
    public ReglaDeNegocioException(String mensaje) { super(mensaje); }
}
