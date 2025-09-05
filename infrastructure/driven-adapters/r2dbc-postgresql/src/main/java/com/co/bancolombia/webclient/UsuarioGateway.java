package com.co.bancolombia.webclient;

import com.co.bancolombia.model.usuario.Usuario;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface UsuarioGateway {
    Mono<Usuario> findByDocumento(Long documento);
}
