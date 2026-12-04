package com.hertz.notificacion.service;

import com.hertz.notificacion.entity.Canal;

/** Cómo sale el mensaje. Hoy es simulado; para enviar de verdad basta con otra implementación. */
public interface Enviador {

    /** Envía o lanza una excepción si no se pudo. */
    void enviar(Canal canal, String destinatario, String asunto, String mensaje);
}
