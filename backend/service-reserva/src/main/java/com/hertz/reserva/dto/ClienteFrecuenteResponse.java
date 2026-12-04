package com.hertz.reserva.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Un cliente en el reporte de clientes frecuentes (las reservas canceladas no cuentan). */
public record ClienteFrecuenteResponse(UUID idCliente, String nombre, String documento, long reservas,
                                       long finalizadas, long diasAlquilados, LocalDate ultimoAlquiler) {
}
