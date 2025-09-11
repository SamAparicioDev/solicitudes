package com.co.bancolombia.usecase.solicitud;

import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.solicitud.gateways.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class SolicitudUseCase {
    private final SolicitudRepository solicitudRepository;

    public Mono<SolicitudUsuarioDTO> crearSolicitud(Solicitud solicitud) {
      return  solicitudRepository.crearSolicitud(solicitud);
    }
    public Flux<SolicitudUsuarioDTO> obtenerSolicitudes(Estado estado, Integer elementos) {
        return solicitudRepository.obtenerSolicitudes(estado, elementos);
    }

    public Mono<SolicitudUsuarioDTO> actualizarEstadoSolicitud(Long idSolicitud, Estado estado) {
        return solicitudRepository.actualizarEstadoSolicitud(idSolicitud, estado);
    }
}
