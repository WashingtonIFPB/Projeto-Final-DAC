package br.edu.dac.manager.api;

import br.edu.dac.manager.business.NegocioException;
import br.edu.dac.manager.infra.InfraException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<Map<String, String>> negocio(NegocioException e) {
        HttpStatus status = switch (e.tipo()) {
            case VALIDACAO -> HttpStatus.BAD_REQUEST;
            case CONFLITO -> HttpStatus.CONFLICT;
            case NAO_ENCONTRADO -> HttpStatus.NOT_FOUND;
        };
        return ResponseEntity.status(status).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(InfraException.class)
    public ResponseEntity<Map<String, String>> infra(InfraException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("erro", e.getMessage()));
    }
}
