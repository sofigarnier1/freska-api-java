package ar.freska.api.errores;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte los errores en respuestas JSON con un mensaje en español. */
@RestControllerAdvice
public class ManejoDeErrores {

    @ExceptionHandler(ReglaDeNegocioException.class)
    ResponseEntity<Map<String, String>> reglaDeNegocio(ReglaDeNegocioException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(NoEncontradoException.class)
    ResponseEntity<Map<String, String>> noEncontrado(NoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> datosInvalidos(MethodArgumentNotValidException e) {
        String campo = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField()).findFirst().orElse("pedido");
        return ResponseEntity.badRequest().body(Map.of("error", "Dato inválido: " + campo));
    }
}
