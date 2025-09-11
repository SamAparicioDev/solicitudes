package com.co.bancolombia.r2dbc;


import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Plazo;
import com.co.bancolombia.model.solicitud.TipoPrestamo;
import org.springframework.data.annotation.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("solicitud")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder(toBuilder = true)
public class SolicitudEntity {

    @Id
    private Long id;
    private Long documento;
    private Double monto;
    @Builder.Default
    private Estado estado = Estado.PENDIENTE_DE_REVISION;
    private Plazo plazo;
    private TipoPrestamo tipoPrestamo;
    @Builder.Default
    private LocalDateTime fechaCreacion = LocalDateTime.now();


}
