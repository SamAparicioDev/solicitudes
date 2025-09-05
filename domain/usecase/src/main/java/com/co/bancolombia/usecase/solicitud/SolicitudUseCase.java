package com.co.bancolombia.usecase.solicitud;

import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.solicitud.gateways.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class SolicitudUseCase {
    private final SolicitudRepository solicitudRepository;

    public Mono<SolicitudUsuarioDTO> crearSolicitud(Solicitud solicitud) {
      return  solicitudRepository.crearSolicitud(solicitud);
    }
}
