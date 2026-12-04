package com.hertz.cliente.dto;

import java.time.LocalDate;
import java.util.List;

/** Clientes registrados en un periodo: total por mes (para el gráfico) y el detalle (para la tabla y Excel). */
public record ReporteNuevosResponse(LocalDate desde, LocalDate hasta, int total, List<Mes> porMes,
                                    List<ClienteResponse> clientes) {

    public record Mes(String mes, long cantidad) {
    }
}
