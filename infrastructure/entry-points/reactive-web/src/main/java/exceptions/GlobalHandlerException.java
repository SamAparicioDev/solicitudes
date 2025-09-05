package exceptions;

import com.co.bancolombia.model.excepciones.IncorrectJwtException;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalHandlerException {
    @ExceptionHandler(IncorrectJwtException.class)
    public Mono<ResponseEntity<String>> handle(RuntimeException e) {
        return Mono.just(new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST));
    }
}
