package com.hertz.notificacion.controller;

import com.hertz.notificacion.dto.NotificacionRequest;
import com.hertz.notificacion.dto.NotificacionResponse;
import com.hertz.notificacion.dto.PaginaNotificacionesResponse;
import com.hertz.notificacion.service.NotificacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notificacion")
public class NotificacionController {

    private final NotificacionService service;

    public NotificacionController(NotificacionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NotificacionResponse enviar(@Valid @RequestBody NotificacionRequest pedido,
                                       @RequestHeader(value = "X-Usuario", required = false) String usuario) {
        return service.enviar(pedido, usuario);
    }

    // ?idReserva=...&pagina=0&tamano=20
    @GetMapping
    public PaginaNotificacionesResponse listar(@RequestParam(required = false) UUID idReserva,
                                               @RequestParam(required = false) Integer pagina,
                                               @RequestParam(required = false) Integer tamano) {
        return service.listar(idReserva, pagina, tamano);
    }
}
