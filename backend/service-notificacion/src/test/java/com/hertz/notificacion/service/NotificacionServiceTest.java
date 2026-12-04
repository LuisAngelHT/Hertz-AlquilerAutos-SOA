package com.hertz.notificacion.service;

import com.hertz.notificacion.dto.NotificacionRequest;
import com.hertz.notificacion.entity.Canal;
import com.hertz.notificacion.entity.EstadoNotificacion;
import com.hertz.notificacion.entity.Notificacion;
import com.hertz.notificacion.entity.TipoNotificacion;
import com.hertz.notificacion.exception.NotificacionException;
import com.hertz.notificacion.repository.NotificacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificacionServiceTest {

    private final NotificacionRepository repositorio = mock(NotificacionRepository.class);
    private final Enviador enviador = mock(Enviador.class);
    private final NotificacionService service = new NotificacionService(repositorio, enviador);

    @BeforeEach
    void guardarDevuelveLoMismo() {
        when(repositorio.save(any(Notificacion.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static NotificacionRequest pedido(String destinatario, Canal canal) {
        return new NotificacionRequest(destinatario, canal, "Asunto", "Mensaje", null, null, null, null);
    }

    @Test
    void enviaUnCorreoValido() {
        var respuesta = service.enviar(pedido("ana@example.com", Canal.EMAIL), null);
        assertEquals(EstadoNotificacion.ENVIADO, respuesta.estado());
        assertEquals(TipoNotificacion.GENERAL, respuesta.tipo());
        verify(enviador).enviar(Canal.EMAIL, "ana@example.com", "Asunto", "Mensaje");
    }

    @Test
    void elSmsExigeNueveDigitos() {
        assertEquals(EstadoNotificacion.ENVIADO, service.enviar(pedido("987654321", Canal.SMS), null).estado());
        assertEquals("DESTINATARIO_INVALIDO", assertThrows(NotificacionException.class,
                () -> service.enviar(pedido("12345", Canal.SMS), null)).getCodigo());
    }

    @Test
    void rechazaUnCorreoMalFormadoSinGuardarNada() {
        assertThrows(NotificacionException.class, () -> service.enviar(pedido("ana-sin-arroba", Canal.EMAIL), null));
        verify(repositorio, never()).save(any());
    }

    @Test
    void siElEnvioFallaQuedaRegistradoComoFallido() {
        doThrow(new IllegalStateException("sin red")).when(enviador).enviar(any(), any(), any(), any());
        assertEquals(EstadoNotificacion.FALLIDO,
                service.enviar(pedido("ana@example.com", Canal.EMAIL), null).estado());
    }
}
