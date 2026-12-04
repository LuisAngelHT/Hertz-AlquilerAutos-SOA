package com.hertz.reserva.service;

import com.hertz.reserva.client.ClienteClient;
import com.hertz.reserva.client.ClienteClient.ClienteInfo;
import com.hertz.reserva.client.NotificacionClient;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AvisosClienteTest {

    private final ClienteClient clientes = mock(ClienteClient.class);
    private final NotificacionClient notificaciones = mock(NotificacionClient.class);
    private final AvisosCliente avisos = new AvisosCliente(clientes, notificaciones, Runnable::run);

    private final AvisosCliente.DatosAviso datos = new AvisosCliente.DatosAviso(UUID.randomUUID(), UUID.randomUUID(),
            "ABC-101", "LIMA_AEROPUERTO", "LIMA_AEROPUERTO", LocalDate.now(), LocalDate.now().plusDays(2));

    private static ClienteInfo cliente(String correo) {
        return new ClienteInfo(UUID.randomUUID(), "DNI", "45678912", "Ana", "Quispe", correo, "987654321",
                "Q45678912", LocalDate.now().plusYears(1));
    }

    @Test
    void laEntregaAvisaAlCorreoDelClienteConElContrato() {
        when(clientes.obtener(datos.idCliente())).thenReturn(cliente("ana@example.com"));
        when(notificaciones.enviar(any())).thenReturn(true);

        avisos.vehiculoEntregado(datos);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> pedido = ArgumentCaptor.forClass(Map.class);
        verify(notificaciones).enviar(pedido.capture());
        assertEquals("ana@example.com", pedido.getValue().get("destinatario"));
        assertEquals("ENTREGA", pedido.getValue().get("tipo"));
        assertEquals(datos.idReserva(), pedido.getValue().get("idReserva"));
    }

    @Test
    void unFalloAlAvisarNoSeVeFuera() {
        when(clientes.obtener(datos.idCliente())).thenThrow(new IllegalStateException("ServicioCliente caído"));
        assertDoesNotThrow(() -> avisos.vehiculoDevuelto(datos));
        verify(notificaciones, never()).enviar(any());
    }

    @Test
    void sinCorreoNoSeEnvia() {
        when(clientes.obtener(datos.idCliente())).thenReturn(cliente(" "));
        avisos.reservaConfirmada(datos);
        verify(notificaciones, never()).enviar(any());
    }
}
