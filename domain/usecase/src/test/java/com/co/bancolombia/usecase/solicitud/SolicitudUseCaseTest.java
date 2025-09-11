package com.co.bancolombia.usecase.solicitud;

import com.co.bancolombia.model.SolicitudUsuarioDTO;
import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Plazo;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.solicitud.TipoPrestamo;
import com.co.bancolombia.model.solicitud.gateways.SolicitudRepository;
import com.co.bancolombia.model.usuario.Usuario;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import static org.mockito.Mockito.verify;

public class SolicitudUseCaseTest {
    private SolicitudRepository solicitudRepository;
    private SolicitudUseCase solicitudUseCase;
    private static Solicitud solicitud;
    private static Usuario usuario;

    @BeforeEach
    void init(){
       this.solicitudRepository = Mockito.mock(SolicitudRepository.class);
       this.solicitudUseCase = new SolicitudUseCase(solicitudRepository);
    }
    @BeforeAll
    static void setUp(){
        solicitud = new Solicitud(1L,10923323L,3.3132, Estado.PENDIENTE_DE_REVISION, Plazo.DIECIOCHO_MESES, TipoPrestamo.ESTUDIOS);
        usuario = new Usuario(1L,"Jhonathan","Samuel","samaparicio@gmail.com",1090535165L,"321331L", 1L,2500000.0);
    }
    @Test
    void crearSolicitudTest(){
        Mockito.when(solicitudRepository.crearSolicitud(solicitud)).thenReturn(Mono.just(new SolicitudUsuarioDTO(solicitud, usuario)));
        StepVerifier.create(solicitudUseCase.crearSolicitud(solicitud))
                .expectNext(new SolicitudUsuarioDTO(solicitud, usuario))
                .verifyComplete()
        ;

        verify(solicitudRepository).crearSolicitud(solicitud);
    }

    @Test
    void obtenerSolicitudesTest(){
        Mockito.when(solicitudRepository.obtenerSolicitudes(Estado.PENDIENTE_DE_REVISION, 5))
                .thenReturn(Flux.just(new SolicitudUsuarioDTO(solicitud, usuario)));
        StepVerifier.create(solicitudUseCase.obtenerSolicitudes(Estado.PENDIENTE_DE_REVISION, 5))
                .expectNext(new SolicitudUsuarioDTO(solicitud, usuario))
                .verifyComplete();
        verify(solicitudRepository).obtenerSolicitudes(Estado.PENDIENTE_DE_REVISION, 5);
    }


}
