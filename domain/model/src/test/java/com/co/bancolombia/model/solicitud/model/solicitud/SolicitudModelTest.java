package com.co.bancolombia.model.solicitud.model.solicitud;


import com.co.bancolombia.model.solicitud.Estado;
import com.co.bancolombia.model.solicitud.Plazo;
import com.co.bancolombia.model.solicitud.Solicitud;
import com.co.bancolombia.model.solicitud.TipoPrestamo;
import com.co.bancolombia.model.usuario.Usuario;
import org.junit.jupiter.api.Test;


public class SolicitudModelTest {

    @Test
    void testValidarSolicitud(){
        Solicitud solicitud = new Solicitud(1L,10923323L,3.3132, Estado.PENDIENTE_DE_REVISION, Plazo.DIECIOCHO_MESES, TipoPrestamo.ESTUDIOS);
        assert solicitud.getId() > 0;
        assert solicitud.getDocumento() > 0 && solicitud.getDocumento() < 9999999999L;
        assert solicitud.getMonto() > 0;
        assert solicitud.getEstado() != null;
        assert solicitud.getPlazo() != null;
        assert solicitud.getTipoPrestamo() != null;
    }

    @Test
    void testValidarUsuario(){
        Usuario usuario = new Usuario(1L,"Jhonathan","Samuel","samaparicio@gmail.com",1090535165L,"321331L", 1L,2500000.0);
        assert usuario.getId() > 0;
        assert usuario.getNombre() != null && !usuario.getNombre().isEmpty();
        assert usuario.getApellido() != null && !usuario.getApellido().isEmpty();
        assert usuario.getEmail() != null && !usuario.getEmail().isEmpty();
        assert usuario.getDocumentoIdentidad() > 0 && usuario.getDocumentoIdentidad() < 9999999999L;
        assert usuario.getTelefono() != null && !usuario.getTelefono().isEmpty();
        assert usuario.getRolId() > 0 && usuario.getRolId() < 3L;
        assert usuario.getSalarioBase() > 0;
    }
}
