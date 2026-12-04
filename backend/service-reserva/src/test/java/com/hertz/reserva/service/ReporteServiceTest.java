package com.hertz.reserva.service;

import com.hertz.reserva.entity.EstadoReserva;
import com.hertz.reserva.entity.Reserva;
import com.hertz.reserva.exception.ReservaException;
import com.hertz.reserva.repository.ReservaRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReporteServiceTest {

    private final ReservaRepository reservas = mock(ReservaRepository.class);
    private final ReporteService service = new ReporteService(reservas);

    private static Reserva reserva(UUID cliente, String nombre, String sede, int dias, EstadoReserva estado) {
        Reserva r = mock(Reserva.class);
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        when(r.getIdCliente()).thenReturn(cliente);
        when(r.getClienteNombre()).thenReturn(nombre);
        when(r.getSucursalRecojo()).thenReturn(sede);
        when(r.getSucursalDevolucion()).thenReturn(sede);
        when(r.getFechaInicio()).thenReturn(inicio);
        when(r.getFechaFin()).thenReturn(inicio.plusDays(dias - 1));
        when(r.getEstado()).thenReturn(estado);
        return r;
    }

    @Test
    void ordenaPorCantidadSinContarCanceladasYRespetaLaSede() {
        UUID ana = UUID.randomUUID();
        UUID luis = UUID.randomUUID();
        List<Reserva> todas = List.of(
                reserva(ana, "Ana", "LIMA_AEROPUERTO", 2, EstadoReserva.FINALIZADA),
                reserva(ana, "Ana", "LIMA_AEROPUERTO", 3, EstadoReserva.CONFIRMADA),
                reserva(ana, "Ana", "LIMA_AEROPUERTO", 9, EstadoReserva.CANCELADA),
                reserva(luis, "Luis", "CUSCO_AEROPUERTO", 1, EstadoReserva.FINALIZADA));
        when(reservas.findAll()).thenReturn(todas);

        var general = service.clientesFrecuentes(null, "ADMINISTRADOR", null);
        assertEquals("Ana", general.get(0).nombre());
        assertEquals(2, general.get(0).reservas());
        assertEquals(1, general.get(0).finalizadas());
        assertEquals(5, general.get(0).diasAlquilados());
        assertEquals(2, general.size());

        var cusco = service.clientesFrecuentes(10, "AGENTE", "CUSCO_AEROPUERTO");
        assertEquals(1, cusco.size());
        assertEquals("Luis", cusco.get(0).nombre());
    }

    @Test
    void elClienteNoPuedeVerReportes() {
        assertThrows(ReservaException.class, () -> service.clientesFrecuentes(10, "CLIENTE", null));
    }
}
