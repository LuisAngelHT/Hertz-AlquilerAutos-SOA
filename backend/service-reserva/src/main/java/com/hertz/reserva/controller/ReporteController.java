package com.hertz.reserva.controller;

import com.hertz.reserva.dto.ClienteFrecuenteResponse;
import com.hertz.reserva.service.ReporteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reserva/reportes")
public class ReporteController {

    private final ReporteService service;

    public ReporteController(ReporteService service) {
        this.service = service;
    }

    @GetMapping("/clientes-frecuentes")
    public List<ClienteFrecuenteResponse> clientesFrecuentes(
            @RequestParam(required = false) Integer limite,
            @RequestHeader(value = "X-Rol", required = false) String rol,
            @RequestHeader(value = "X-Sucursal", required = false) String sucursal) {
        return service.clientesFrecuentes(limite, rol, sucursal);
    }
}
