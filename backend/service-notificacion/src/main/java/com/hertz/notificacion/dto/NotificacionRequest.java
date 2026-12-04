package com.hertz.notificacion.dto;

import com.hertz.notificacion.entity.Canal;
import com.hertz.notificacion.entity.TipoNotificacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Entrada de enviarNotificacion. idReserva y tipo son opcionales y sirven para no repetir avisos. */
public record NotificacionRequest(
        @NotBlank(message = "El destinatario es obligatorio") @Size(max = 120) String destinatario,
        @NotNull(message = "El canal es obligatorio (EMAIL o SMS)") Canal canal,
        @Size(max = 150) String asunto,
        @NotBlank(message = "El mensaje es obligatorio") @Size(max = 2000) String mensaje,
        @Size(max = 200) String adjunto,
        UUID idCliente,
        UUID idReserva,
        TipoNotificacion tipo) {
}
