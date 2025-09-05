package com.co.bancolombia.model.solicitud;
import lombok.*;
//import lombok.NoArgsConstructor;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class Solicitud {
    private Long id;
    private Long documento;
    private Double monto;
    private Estado estado;
    private Plazo plazo;
    private TipoPrestamo tipoPrestamo;

}
