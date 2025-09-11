package com.co.bancolombia.r2dbc;

import com.co.bancolombia.model.solicitud.Estado;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface SolicitudEntityRepository extends ReactiveCrudRepository<SolicitudEntity, Long>, ReactiveQueryByExampleExecutor<SolicitudEntity> {
        @Query("SELECT * FROM  solicitud WHERE estado = :estado LIMIT :elementos OFFSET 0")
        Flux<SolicitudEntity> findAllByEstado(@Param("estado") Estado estado, @Param("elementos") Integer elementos);
}
