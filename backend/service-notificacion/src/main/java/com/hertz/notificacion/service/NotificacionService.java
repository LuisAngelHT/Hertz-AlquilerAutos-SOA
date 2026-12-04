package com.hertz.notificacion.service;

import com.hertz.notificacion.dto.NotificacionRequest;
import com.hertz.notificacion.dto.NotificacionResponse;
import com.hertz.notificacion.dto.PaginaNotificacionesResponse;
import com.hertz.notificacion.entity.Canal;
import com.hertz.notificacion.entity.EstadoNotificacion;
import com.hertz.notificacion.entity.Notificacion;
import com.hertz.notificacion.entity.TipoNotificacion;
import com.hertz.notificacion.exception.NotificacionException;
import com.hertz.notificacion.repository.NotificacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.regex.Pattern;

/** SVC-06: enviarNotificacion(destinatario, canal, mensaje) y consulta de lo enviado. */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");
    static final int TAMANO_MAXIMO = 50;

    private final NotificacionRepository repositorio;
    private final Enviador enviador;

    public NotificacionService(NotificacionRepository repositorio, Enviador enviador) {
        this.repositorio = repositorio;
        this.enviador = enviador;
    }

    public NotificacionResponse enviar(NotificacionRequest pedido, String solicitadoPor) {
        String destinatario = pedido.destinatario().trim();
        validarDestinatario(pedido.canal(), destinatario);
        TipoNotificacion tipo = pedido.tipo() == null ? TipoNotificacion.GENERAL : pedido.tipo();

        // Repetir una entrega o devolución no debe mandar dos veces el mismo aviso.
        if (pedido.idReserva() != null && tipo != TipoNotificacion.GENERAL) {
            var previa = repositorio.findFirstByIdReservaAndTipoAndEstado(pedido.idReserva(), tipo,
                    EstadoNotificacion.ENVIADO);
            if (previa.isPresent()) {
                return NotificacionResponse.de(previa.get());
            }
        }

        EstadoNotificacion estado = EstadoNotificacion.ENVIADO;
        try {
            enviador.enviar(pedido.canal(), destinatario, pedido.asunto(), pedido.mensaje());
        } catch (RuntimeException ex) {
            log.warn("No se pudo enviar el aviso {}: {}", tipo, ex.getMessage());
            estado = EstadoNotificacion.FALLIDO;
        }
        String autor = solicitadoPor == null || solicitadoPor.isBlank() ? "DESCONOCIDO" : solicitadoPor.trim();
        return NotificacionResponse.de(repositorio.save(new Notificacion(pedido.idCliente(), pedido.idReserva(), tipo,
                pedido.canal(), destinatario, pedido.asunto(), pedido.mensaje(), pedido.adjunto(), estado, autor)));
    }

    public PaginaNotificacionesResponse listar(UUID idReserva, Integer pagina, Integer tamano) {
        int paginaPedida = pagina == null ? 0 : Math.max(0, pagina);
        int tamanoPedido = tamano == null ? 20 : Math.min(TAMANO_MAXIMO, Math.max(1, tamano));
        var pedido = PageRequest.of(paginaPedida, tamanoPedido, Sort.by(Sort.Direction.DESC, "fechaEnvio"));
        Page<Notificacion> resultado = idReserva == null
                ? repositorio.findAll(pedido)
                : repositorio.findByIdReserva(idReserva, pedido);
        return new PaginaNotificacionesResponse(resultado.getTotalElements(), paginaPedida, tamanoPedido,
                resultado.getTotalPages(), resultado.getContent().stream().map(NotificacionResponse::de).toList());
    }

    private static void validarDestinatario(Canal canal, String destinatario) {
        if (canal == Canal.EMAIL && !EMAIL.matcher(destinatario).matches()) {
            throw NotificacionException.destinatarioInvalido("El correo no tiene un formato válido");
        }
        if (canal == Canal.SMS && !TELEFONO.matcher(destinatario).matches()) {
            throw NotificacionException.destinatarioInvalido("El teléfono para SMS debe tener 9 dígitos");
        }
    }
}
