package com.hertz.reserva.service;

import com.hertz.reserva.client.ClienteClient;
import com.hertz.reserva.client.NotificacionClient;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Avisos al cliente al confirmar la reserva, entregar el vehículo y recibirlo. Se envían en segundo plano:
 * quien atiende en el mostrador no espera, y cualquier fallo solo queda en el registro.
 */
@Component
public class AvisosCliente {

    private static final Logger log = LoggerFactory.getLogger(AvisosCliente.class);

    /** Lo que el mensaje necesita de la reserva, copiado antes de pasar al otro hilo. */
    public record DatosAviso(UUID idReserva, UUID idCliente, String placa, String sucursalRecojo,
                             String sucursalDevolucion, LocalDate fechaInicio, LocalDate fechaFin) {
    }

    private final ClienteClient clientes;
    private final NotificacionClient notificaciones;
    private final Executor ejecutor;

    @Autowired
    public AvisosCliente(ClienteClient clientes, NotificacionClient notificaciones) {
        // Un solo hilo y cola acotada: si se acumulan avisos se descartan en vez de gastar memoria.
        this(clientes, notificaciones, new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(100), tarea -> {
            Thread hilo = new Thread(tarea, "avisos-cliente");
            hilo.setDaemon(true);
            return hilo;
        }));
    }

    AvisosCliente(ClienteClient clientes, NotificacionClient notificaciones, Executor ejecutor) {
        this.clientes = clientes;
        this.notificaciones = notificaciones;
        this.ejecutor = ejecutor;
    }

    public void reservaConfirmada(DatosAviso r) {
        avisar(r, "RESERVA_CONFIRMADA", "Reserva confirmada",
                "tu reserva " + codigo(r) + " quedó confirmada del " + r.fechaInicio() + " al " + r.fechaFin()
                        + ". Recojo en " + r.sucursalRecojo() + ".", null);
    }

    public void vehiculoEntregado(DatosAviso r) {
        avisar(r, "ENTREGA", "Entrega del vehículo y contrato",
                "recibiste el vehículo " + r.placa() + " de la reserva " + codigo(r) + ". Devuélvelo el "
                        + r.fechaFin() + " en " + r.sucursalDevolucion() + ".",
                "Contrato de la reserva " + codigo(r));
    }

    public void vehiculoDevuelto(DatosAviso r) {
        avisar(r, "DEVOLUCION", "Devolución registrada",
                "registramos la devolución del vehículo " + r.placa() + " y el cierre del contrato de la reserva "
                        + codigo(r) + ".", null);
    }

    private void avisar(DatosAviso r, String tipo, String asunto, String texto, String adjunto) {
        try {
            ejecutor.execute(() -> {
                try {
                    var cliente = clientes.obtener(r.idCliente());
                    if (cliente.email() == null || cliente.email().isBlank()) {
                        log.warn("El cliente de la reserva {} no tiene correo: sin aviso {}", r.idReserva(), tipo);
                        return;
                    }
                    Map<String, Object> pedido = new HashMap<>();
                    pedido.put("destinatario", cliente.email().trim());
                    pedido.put("canal", "EMAIL");
                    pedido.put("asunto", "Hertz · " + asunto);
                    pedido.put("mensaje", "Hola " + cliente.nombres() + ", " + texto);
                    pedido.put("adjunto", adjunto);
                    pedido.put("idCliente", r.idCliente());
                    pedido.put("idReserva", r.idReserva());
                    pedido.put("tipo", tipo);
                    if (!notificaciones.enviar(pedido)) {
                        log.warn("No se pudo avisar {} de la reserva {}", tipo, r.idReserva());
                    }
                } catch (RuntimeException ex) {
                    log.warn("No se pudo avisar {} de la reserva {}: {}", tipo, r.idReserva(), ex.getMessage());
                }
            });
        } catch (RuntimeException ex) {
            log.warn("Aviso {} de la reserva {} descartado: {}", tipo, r.idReserva(), ex.getMessage());
        }
    }

    private static String codigo(DatosAviso r) {
        return r.idReserva().toString().substring(0, 8);
    }

    @PreDestroy
    void cerrar() {
        if (ejecutor instanceof ExecutorService servicio) {
            servicio.shutdown();
        }
    }
}
