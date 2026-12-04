package com.hertz.notificacion.exception;

import org.springframework.http.HttpStatus;

public class NotificacionException extends RuntimeException {

    private final String codigo;
    private final HttpStatus status;

    public NotificacionException(String codigo, HttpStatus status, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
        this.status = status;
    }

    public static NotificacionException destinatarioInvalido(String mensaje) {
        return new NotificacionException("DESTINATARIO_INVALIDO", HttpStatus.BAD_REQUEST, mensaje);
    }

    public String getCodigo() { return codigo; }
    public HttpStatus getStatus() { return status; }
}
