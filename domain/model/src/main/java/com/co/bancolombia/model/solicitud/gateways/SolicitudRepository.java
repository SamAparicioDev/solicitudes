package com.co.bancolombia.model.solicitud.gateways;

import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.solicitud.Solicitud;
import reactor.core.publisher.Mono;

public interface SolicitudRepository {
    Mono<SolicitudUsuarioDTO> crearSolicitud(Solicitud solicitud);
}
