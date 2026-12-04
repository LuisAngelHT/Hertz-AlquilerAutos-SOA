package com.hertz.notificacion.dto;

import java.util.List;

public record PaginaNotificacionesResponse(long total, int pagina, int tamano, int totalPaginas,
                                           List<NotificacionResponse> notificaciones) {
}
