package com.hertz.notificacion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Un aviso al cliente y su resultado. Se guarda en notificacion.notificacion y no se modifica. */
@Entity
@Table(name = "notificacion", schema = "notificacion")
public class Notificacion {

    @Id
    private UUID id;

    @Column(name = "id_cliente")
    private UUID idCliente;

    @Column(name = "id_reserva")
    private UUID idReserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoNotificacion tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Canal canal;

    @Column(nullable = false, length = 120)
    private String destinatario;

    @Column(length = 150)
    private String asunto;

    @Column(nullable = false, length = 2000)
    private String mensaje;

    @Column(length = 200)
    private String adjunto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoNotificacion estado;

    @Column(name = "solicitado_por", nullable = false, length = 120)
    private String solicitadoPor;

    @Column(name = "fecha_envio", nullable = false)
    private Instant fechaEnvio;

    protected Notificacion() {
    }

    public Notificacion(UUID idCliente, UUID idReserva, TipoNotificacion tipo, Canal canal, String destinatario,
                        String asunto, String mensaje, String adjunto, EstadoNotificacion estado, String solicitadoPor) {
        this.id = UUID.randomUUID();
        this.idCliente = idCliente;
        this.idReserva = idReserva;
        this.tipo = tipo;
        this.canal = canal;
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.adjunto = adjunto;
        this.estado = estado;
        this.solicitadoPor = solicitadoPor;
        this.fechaEnvio = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getIdCliente() { return idCliente; }
    public UUID getIdReserva() { return idReserva; }
    public TipoNotificacion getTipo() { return tipo; }
    public Canal getCanal() { return canal; }
    public String getDestinatario() { return destinatario; }
    public String getAsunto() { return asunto; }
    public String getMensaje() { return mensaje; }
    public String getAdjunto() { return adjunto; }
    public EstadoNotificacion getEstado() { return estado; }
    public String getSolicitadoPor() { return solicitadoPor; }
    public Instant getFechaEnvio() { return fechaEnvio; }
}
