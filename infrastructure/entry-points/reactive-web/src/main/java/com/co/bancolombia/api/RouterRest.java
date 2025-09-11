package com.co.bancolombia.api;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {
    @Bean
    public RouterFunction<ServerResponse> routerFunction(Handler handler) {
        return route(POST("/api/solicitud"), handler::crearSolicitud)
                .andRoute(GET( "/api/solicitudes"), handler::obtenerSolicitudesPorEstado)
                .andRoute(PATCH("/api/solicitud/{idSolicitud}"), handler::actualizarEstadoSolicitud);
    }
}
