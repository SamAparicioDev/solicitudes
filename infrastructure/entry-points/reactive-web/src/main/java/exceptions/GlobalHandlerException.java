package exceptions;

import com.co.bancolombia.model.excepciones.IncorrectJwtException;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Order(-2)
public class GlobalHandlerException implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if(exchange.getResponse().isCommitted()){
            return Mono.error(ex);
        }

        HttpStatus httpStatus;
        String message = ex.getMessage();

        switch (ex){
           case IncorrectJwtException incorrectJwtException -> httpStatus = HttpStatus.UNAUTHORIZED;
            default -> throw new IllegalStateException("Unexpected value: " + ex);
        }
        return Mono.empty();
    }
}
