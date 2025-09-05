package com.co.bancolombia.r2dbc;

import com.co.bancolombia.SolicitudMapper;
import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.excepciones.IncorrectJwtException;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.solicitud.gateways.SolicitudRepository;
import com.co.bancolombia.r2dbc.helper.ReactiveAdapterOperations;
import com.co.bancolombia.webclient.UsuarioGateway;
import lombok.extern.log4j.Log4j2;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@Log4j2
public class SolicitudAdapter extends ReactiveAdapterOperations<Solicitud, SolicitudEntity, Long, SolicitudEntityRepository>
implements SolicitudRepository{

    private final SolicitudEntityRepository solicitudEntityRepository;

    private final UsuarioGateway usuarioGateway;

    public SolicitudAdapter(SolicitudEntityRepository repository, ObjectMapper mapper, UsuarioGateway usuarioGateway) {
        super(repository, mapper, d -> mapper.map(d, Solicitud.class));
        this.solicitudEntityRepository = repository;
        this.usuarioGateway = usuarioGateway;
    }


    @Override
    public Mono<SolicitudUsuarioDTO> crearSolicitud(Solicitud solicitud) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .doOnNext(auth -> log.info("Autenticación obtenida: {}", auth.getName()))
                .flatMap(auth -> {
                    Long documentoJwt = (Long) auth.getDetails();
                    Long documentoBody = solicitud.getDocumento();

                    log.info("Documento en JWT: {}, Documento en body: {}", documentoJwt, documentoBody);

                    if (!documentoJwt.equals(documentoBody)) {
                        log.warn("Documento no coincide: JWT={} Body={}", documentoJwt, documentoBody);
                        return Mono.error(new IncorrectJwtException("El documento del JWT no coincide con el del body"));
                    }

                    return solicitudEntityRepository.save(SolicitudMapper.toSolicitudEntity(solicitud))
                            .doOnNext(saved -> log.info("Solicitud guardada con ID: {}", saved.getId()))
                            .flatMap(savedEntity -> {
                                SolicitudUsuarioDTO dto = new SolicitudUsuarioDTO();
                                dto.setSolicitud(SolicitudMapper.toSolicitud(savedEntity));

                                return usuarioGateway.findByDocumento(documentoBody)
                                        .doOnNext(usuario -> log.info("Usuario encontrado con documento: {}", documentoBody))
                                        .map(usuario -> {
                                            dto.setUsuario(usuario);
                                            return dto;
                                        });
                            });
                })
                .doOnSuccess(dto -> log.info("SolicitudUsuarioDTO creado exitosamente"))
                .doOnError(e -> log.error("Error en crearSolicitud: {}", e.getMessage(), e));
    }

}
