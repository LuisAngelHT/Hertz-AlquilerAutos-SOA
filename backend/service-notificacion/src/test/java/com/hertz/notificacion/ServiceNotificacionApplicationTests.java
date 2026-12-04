package com.hertz.notificacion;

import com.hertz.notificacion.dto.NotificacionRequest;
import com.hertz.notificacion.entity.Canal;
import com.hertz.notificacion.entity.TipoNotificacion;
import com.hertz.notificacion.service.NotificacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Base H2 en memoria y secreto de prueba: el contexto carga sin Supabase ni variables de entorno.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:notificacion;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS notificacion",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "gateway.secret=test-only-gateway-secret"
})
class ServiceNotificacionApplicationTests {

    @Autowired
    private NotificacionService service;

    @Test
    void guardaUnSoloAvisoPorReservaYTipo() {
        UUID reserva = UUID.randomUUID();
        var pedido = new NotificacionRequest("ana@example.com", Canal.EMAIL, "Entrega", "Tu auto fue entregado",
                null, UUID.randomUUID(), reserva, TipoNotificacion.ENTREGA);

        var primero = service.enviar(pedido, "agente@hertz.test");
        var segundo = service.enviar(pedido, "agente@hertz.test");

        assertEquals(primero.idNotificacion(), segundo.idNotificacion());
        assertEquals(1, service.listar(reserva, null, null).total());
    }
}
