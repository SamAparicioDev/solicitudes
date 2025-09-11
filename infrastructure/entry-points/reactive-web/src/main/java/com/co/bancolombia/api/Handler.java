package com.co.bancolombia.api;

import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.usecase.solicitud.SolicitudUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.Optional;

@Component
@Log4j2
@RequiredArgsConstructor
public class Handler {

    private final SolicitudUseCase solicitudUseCase;

    public Mono<ServerResponse> crearSolicitud(ServerRequest serverRequest) {
        log.info("Petición recibida en crearSolicitud");
        return serverRequest.bodyToMono(Solicitud.class)
                .doOnNext(s -> log.info("Solicitud recibida: {}", s))
                .flatMap(solicitudUseCase::crearSolicitud)
                .doOnNext(dto -> log.info("DTO creado: {}", dto))
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(e -> {
                    log.error("Error en crearSolicitud", e);
                    return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(Map.of("error", e.getMessage()));
                });
    }

    public Mono<ServerResponse> obtenerSolicitudesPorEstado(ServerRequest serverRequest) {
        String estadoParam = serverRequest.queryParam("estado").orElse("PENDIENTE");
        Estado estado = Estado.valueOf(estadoParam);

        int elementos = serverRequest.queryParam("elementos")
                .map(Integer::valueOf)
                .orElse(10);

        Flux<SolicitudUsuarioDTO> solicitudes = solicitudUseCase.obtenerSolicitudes(estado, elementos);

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(solicitudes, SolicitudUsuarioDTO.class);
    }

    public Mono<ServerResponse> actualizarEstadoSolicitud(ServerRequest serverRequest) {
        Long idSolicitud = Long.valueOf(serverRequest.pathVariable("idSolicitud"));
        String estadoParam = serverRequest.queryParam("estado").orElse("PENDIENTE");
        Estado estado = Estado.valueOf(estadoParam);
        return solicitudUseCase.actualizarEstadoSolicitud(idSolicitud, estado)
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(e -> {
                    log.error("Error en actualizarEstadoSolicitud", e);
                    return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(Map.of("error", e.getMessage()));
                });
    }


}
