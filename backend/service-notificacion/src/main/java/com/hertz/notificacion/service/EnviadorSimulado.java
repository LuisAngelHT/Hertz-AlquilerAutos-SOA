package com.hertz.notificacion.service;

import com.hertz.notificacion.entity.Canal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** No sale nada hacia fuera: deja constancia en el registro (sin el contacto completo ni el texto). */
@Component
public class EnviadorSimulado implements Enviador {

    private static final Logger log = LoggerFactory.getLogger(EnviadorSimulado.class);

    @Override
    public void enviar(Canal canal, String destinatario, String asunto, String mensaje) {
        log.info("Envio simulado por {} a {}: {}", canal, ocultar(destinatario), asunto);
    }

    static String ocultar(String destinatario) {
        int arroba = destinatario.indexOf('@');
        if (arroba > 0) {
            return destinatario.charAt(0) + "***" + destinatario.substring(arroba);
        }
        return "***" + destinatario.substring(Math.max(0, destinatario.length() - 3));
    }
}
