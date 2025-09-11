package com.co.bancolombia.r2dbc;

import com.co.bancolombia.SolicitudMapper;
import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.excepciones.IncorrectJwtException;
import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.solicitud.gateways.SolicitudRepository;
import com.co.bancolombia.r2dbc.helper.ReactiveAdapterOperations;
import com.co.bancolombia.sqs.SqsProducer;
import com.co.bancolombia.webclient.UsuarioGateway;
import lombok.extern.log4j.Log4j2;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@Log4j2
public class SolicitudAdapter extends ReactiveAdapterOperations<Solicitud, SolicitudEntity, Long, SolicitudEntityRepository>
implements SolicitudRepository{

    private final SolicitudEntityRepository solicitudEntityRepository;

    private final UsuarioGateway usuarioGateway;

    private final SqsProducer sqsProducer;

    public SolicitudAdapter(SolicitudEntityRepository repository, ObjectMapper mapper, UsuarioGateway usuarioGateway, SqsProducer sqsProducer) {
        super(repository, mapper, d -> mapper.map(d, Solicitud.class));
        this.solicitudEntityRepository = repository;
        this.usuarioGateway = usuarioGateway;
        this.sqsProducer = sqsProducer;
    }


    @Override
    public Mono<SolicitudUsuarioDTO> crearSolicitud(Solicitud solicitud) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .doOnNext(auth -> log.info("Autenticación obtenida: {}", auth.getName()))
                .flatMap(auth -> {
                    Long documentoJwt = (Long) auth.getDetails();
                    Long documentoBody = solicitud.getDocumento();
                    boolean isUsuario = auth.getAuthorities()
                            .stream().anyMatch((a -> "ROLE_USUARIO".equalsIgnoreCase(a.getAuthority())));
                                    log.info("Documento en JWT: {}, Documento en body: {}", documentoJwt, documentoBody);
                                    log.info("Roles del usuario: {}", auth.getAuthorities());
                                    if (!
                                            isUsuario) {
                                        log.error("El rol del usuario no permite crear solicitudes");
                                        return Mono.error(new IncorrectJwtException("El rol del usuario no permite crear solicitudes"));
                                    }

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

    @Override
    public Flux<SolicitudUsuarioDTO> obtenerSolicitudes(Estado estado, Integer elementos) {
       return ReactiveSecurityContextHolder.getContext()
               .map(SecurityContext::getAuthentication)
               .flatMapMany(authentication -> {
                   boolean isAsesor = authentication.getAuthorities()
                           .stream().anyMatch((a) -> "ROLE_Asesor".equalsIgnoreCase(a.getAuthority()));
                   if (!isAsesor) {
                       log.error("El usuario debe ser un asesor");
                       return Mono.error(() -> new IncorrectJwtException("El usuario debe ser un asesor"));
                   }
                   return solicitudEntityRepository.findAllByEstado(estado, elementos)
                           .map(SolicitudMapper::toSolicitud)
                           .flatMap(solicitud -> {
                               SolicitudUsuarioDTO solicitudUsuarioDTO = new SolicitudUsuarioDTO();
                               solicitudUsuarioDTO.setSolicitud(solicitud);
                               return usuarioGateway.findByDocumento(solicitud.getDocumento()).map((usuario -> {
                                           solicitudUsuarioDTO.setUsuario(usuario);
                                           return solicitudUsuarioDTO;
                                       })).doOnError(e -> log.error("Error en obtener usuario: {}", e.getMessage(), e));
                           });
               });

    }

    @Override
    public Mono<SolicitudUsuarioDTO> actualizarEstadoSolicitud(Long idSolicitud, Estado estado) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(authentication -> {
                    boolean isAdministrador = authentication.getAuthorities().stream()
                            .anyMatch(role -> "ROLE_Administrador".equalsIgnoreCase(role.getAuthority()));

                    if (!isAdministrador) {
                        log.error("Solo un administrador puede aprobar o rechazar una solicitud");
                        return Mono.error(new IncorrectJwtException("El usuario no es administrador"));
                    }

                    return solicitudEntityRepository.findById(idSolicitud)
                            .flatMap((solicitud) -> {
                                // Validaciones
                                if (solicitud.getEstado().equals(estado)) {
                                    log.warn("El estado de la solicitud ya es {}", estado);
                                    return Mono.error(new IllegalArgumentException("El estado de la solicitud ya es " + estado));
                                }
                                if (estado.equals(Estado.APROBADA) || estado.equals(Estado.RECHAZADA)) {
                                    if (!solicitud.getEstado().equals(Estado.PENDIENTE_DE_REVISION)) {
                                        log.warn("Solo se pueden actualizar solicitudes en estado PENDIENTE");
                                        return Mono.error(new IllegalArgumentException("Solo se pueden actualizar solicitudes en estado PENDIENTE"));
                                    }
                                } else {
                                    log.warn("El estado debe ser APROBADA o RECHAZADA");
                                    return Mono.error(new IllegalArgumentException("El estado debe ser APROBADA o RECHAZADA"));
                                }
                                solicitud.setEstado(estado);
                                log.info("Estado actualizado exitosamente");
                                SolicitudUsuarioDTO solicitudUsuarioDTO = new SolicitudUsuarioDTO();
                                solicitudUsuarioDTO.setSolicitud(SolicitudMapper.toSolicitud(solicitud));

                                return solicitudEntityRepository.save(solicitud)
                                        .flatMap(entity -> usuarioGateway.findByDocumento(solicitud.getDocumento()))
                                        .flatMap(usuario -> {
                                            solicitudUsuarioDTO.setUsuario(usuario);
                                            String message = String.format(
                                                    "{\"solicitudId\": %d, \"estado\": \"%s\", \"email\": \"%s\"}",
                                                    solicitud.getId(), estado, usuario.getEmail()
                                            );

                                            return sqsProducer.sendMessage(message)
                                                    .thenReturn(solicitudUsuarioDTO);
                                        });
                            });
                });
    }




}
