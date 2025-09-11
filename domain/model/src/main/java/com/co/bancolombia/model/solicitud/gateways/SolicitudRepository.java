package com.co.bancolombia.model.solicitud.gateways;

import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Solicitud;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface SolicitudRepository {
    Mono<SolicitudUsuarioDTO> crearSolicitud(Solicitud solicitud);
    Flux<SolicitudUsuarioDTO> obtenerSolicitudes(Estado estado, Integer elementos);
    Mono<SolicitudUsuarioDTO> actualizarEstadoSolicitud(Long idSolicitud, Estado estado);
}
