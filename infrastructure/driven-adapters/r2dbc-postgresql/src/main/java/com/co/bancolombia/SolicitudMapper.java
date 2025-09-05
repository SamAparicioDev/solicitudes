package com.co.bancolombia;

import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.r2dbc.SolicitudEntity;

public class SolicitudMapper {
    public static SolicitudEntity toSolicitudEntity(Solicitud solicitud){
        return SolicitudEntity.builder()
                .documento(solicitud.getDocumento())
                .monto(solicitud.getMonto())
                .estado(solicitud.getEstado())
                .plazo(solicitud.getPlazo())
                .tipoPrestamo(solicitud.getTipoPrestamo())
                .build();
    }
    public static Solicitud toSolicitud(SolicitudEntity solicitudEntity){
        return Solicitud.builder()
                .id(solicitudEntity.getId())
                .documento(solicitudEntity.getDocumento())
                .monto(solicitudEntity.getMonto())
                .estado(solicitudEntity.getEstado())
                .plazo(solicitudEntity.getPlazo())
                .tipoPrestamo(solicitudEntity.getTipoPrestamo())
                .build();
    }
}
