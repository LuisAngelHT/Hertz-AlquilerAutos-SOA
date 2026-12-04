package com.hertz.notificacion.dto;

import com.hertz.notificacion.entity.Canal;
import com.hertz.notificacion.entity.EstadoNotificacion;
import com.hertz.notificacion.entity.Notificacion;
import com.hertz.notificacion.entity.TipoNotificacion;

import java.time.Instant;
import java.util.UUID;

public record NotificacionResponse(UUID idNotificacion, EstadoNotificacion estado, Canal canal, Instant fechaEnvio,
                                   TipoNotificacion tipo, String destinatario, String asunto, String mensaje,
                                   String adjunto, UUID idCliente, UUID idReserva) {

    public static NotificacionResponse de(Notificacion n) {
        return new NotificacionResponse(n.getId(), n.getEstado(), n.getCanal(), n.getFechaEnvio(), n.getTipo(),
                n.getDestinatario(), n.getAsunto(), n.getMensaje(), n.getAdjunto(), n.getIdCliente(), n.getIdReserva());
    }
}
