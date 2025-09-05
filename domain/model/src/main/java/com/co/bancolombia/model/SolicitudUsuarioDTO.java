package com.co.bancolombia.model;

import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.usuario.Usuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SolicitudUsuarioDTO {
    private Solicitud solicitud;
    private Usuario usuario;

}
