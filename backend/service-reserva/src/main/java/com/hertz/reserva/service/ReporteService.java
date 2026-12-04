package com.hertz.reserva.service;

import com.hertz.reserva.dto.ClienteFrecuenteResponse;
import com.hertz.reserva.entity.EstadoReserva;
import com.hertz.reserva.entity.Reserva;
import com.hertz.reserva.exception.ReservaException;
import com.hertz.reserva.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Reportes sobre las reservas. El personal de sucursal solo cuenta las que salen o llegan a su sede. */
@Service
public class ReporteService {

    private static final Set<String> ROLES = Set.of("AGENTE", "ADMINISTRADOR", "ADMINISTRADOR_SUCURSAL");

    private final ReservaRepository reservas;

    public ReporteService(ReservaRepository reservas) {
        this.reservas = reservas;
    }

    public List<ClienteFrecuenteResponse> clientesFrecuentes(Integer limite, String rol, String sucursal) {
        if (rol == null || !ROLES.contains(rol)) {
            throw ReservaException.rolNoAutorizado("Solo el personal puede ver los reportes");
        }
        int cuantos = limite == null ? 10 : Math.min(50, Math.max(1, limite));
        return reservas.findAll().stream()
                .filter(r -> r.getEstado() != EstadoReserva.CANCELADA)
                .filter(r -> "ADMINISTRADOR".equals(rol) || (sucursal != null
                        && (sucursal.equals(r.getSucursalRecojo()) || sucursal.equals(r.getSucursalDevolucion()))))
                .collect(Collectors.groupingBy(Reserva::getIdCliente))
                .values().stream()
                .map(ReporteService::resumir)
                .sorted(Comparator.comparingLong(ClienteFrecuenteResponse::reservas)
                        .thenComparingLong(ClienteFrecuenteResponse::diasAlquilados).reversed())
                .limit(cuantos)
                .toList();
    }

    private static ClienteFrecuenteResponse resumir(List<Reserva> propias) {
        // Las reservas antiguas pueden no traer la copia del nombre: se usa cualquiera que la tenga.
        String nombre = propias.stream().map(Reserva::getClienteNombre).filter(Objects::nonNull).findFirst()
                .orElse("Sin nombre registrado");
        String documento = propias.stream().map(Reserva::getClienteDocumento).filter(Objects::nonNull).findFirst()
                .orElse("-");
        return new ClienteFrecuenteResponse(
                propias.get(0).getIdCliente(), nombre, documento, propias.size(),
                propias.stream().filter(r -> r.getEstado() == EstadoReserva.FINALIZADA).count(),
                propias.stream().mapToLong(r -> ChronoUnit.DAYS.between(r.getFechaInicio(), r.getFechaFin()) + 1).sum(),
                propias.stream().map(Reserva::getFechaInicio).max(Comparator.naturalOrder()).orElse(null));
    }
}
