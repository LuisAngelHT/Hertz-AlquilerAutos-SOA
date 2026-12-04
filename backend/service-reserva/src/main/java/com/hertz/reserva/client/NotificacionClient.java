package com.hertz.reserva.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

/**
 * Cliente de ServicioNotificacion (SVC-06). Como pide el documento: reintenta 3 veces con 1 s de espera y,
 * si aun así no responde, se rinde sin lanzar error. Un aviso nunca puede frenar un alquiler.
 */
@Component
public class NotificacionClient {

    private static final Logger log = LoggerFactory.getLogger(NotificacionClient.class);
    private static final int REINTENTOS = 3;

    private final RestClient http;
    private final long esperaMs;

    public NotificacionClient(RestClient notificacionRestClient,
                              @Value("${services.notificacion.espera-ms:1000}") long esperaMs) {
        this.http = notificacionRestClient;
        this.esperaMs = esperaMs;
    }

    /** Devuelve true si ServicioNotificacion recibió el pedido. */
    public boolean enviar(Map<String, Object> pedido) {
        for (int intento = 0; intento <= REINTENTOS; intento++) {
            try {
                http.post().uri("/api/v1/notificacion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(pedido)
                        .retrieve()
                        .toBodilessEntity();
                return true;
            } catch (RestClientResponseException ex) {
                if (ex.getStatusCode().is4xxClientError()) {   // repetirlo daría lo mismo
                    log.warn("ServicioNotificacion rechazó el aviso (HTTP {})", ex.getStatusCode().value());
                    return false;
                }
                log.warn("ServicioNotificacion respondió HTTP {} (intento {})", ex.getStatusCode().value(), intento + 1);
            } catch (RestClientException ex) {
                log.warn("ServicioNotificacion no respondió (intento {}): {}", intento + 1, ex.getMessage());
            }
            if (intento < REINTENTOS && !esperar()) {
                break;
            }
        }
        return false;
    }

    private boolean esperar() {
        try {
            Thread.sleep(esperaMs);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
