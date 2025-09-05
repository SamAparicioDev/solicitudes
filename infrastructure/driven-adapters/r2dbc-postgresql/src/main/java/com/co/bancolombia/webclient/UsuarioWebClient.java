package com.co.bancolombia.webclient;

import com.co.bancolombia.model.usuario.Usuario;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Repository
public class UsuarioWebClient implements UsuarioGateway {

    private final WebClient webClient;

    public UsuarioWebClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://localhost:8081")
                .filter((request, next) ->
                        ReactiveSecurityContextHolder.getContext()
                                .map(SecurityContext::getAuthentication)
                                .flatMap(auth -> {
                                    String token = (String) auth.getCredentials();
                                    ClientRequest newReq = ClientRequest.from(request)
                                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                            .build();
                                    return next.exchange(newReq);
                                })
                                .switchIfEmpty(next.exchange(request))
                )
                .build();
    }

    @Override
    public Mono<Usuario> findByDocumento(Long documento) {
        return webClient.get()
                .uri("/api/usuario/documento/{documento}",documento)
                .retrieve()
                .bodyToMono(Usuario.class);
    }
}
