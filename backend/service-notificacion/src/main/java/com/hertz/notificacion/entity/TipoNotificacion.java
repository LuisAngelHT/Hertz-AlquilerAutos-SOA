package com.hertz.notificacion.entity;

/** Momento del alquiler que origina el aviso. GENERAL es un envío suelto, sin control de duplicados. */
public enum TipoNotificacion {
    RESERVA_CONFIRMADA,
    ENTREGA,
    DEVOLUCION,
    GENERAL
}
