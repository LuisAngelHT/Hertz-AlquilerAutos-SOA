package com.hertz.notificacion.repository;

import com.hertz.notificacion.entity.EstadoNotificacion;
import com.hertz.notificacion.entity.Notificacion;
import com.hertz.notificacion.entity.TipoNotificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NotificacionRepository extends JpaRepository<Notificacion, UUID> {

    Optional<Notificacion> findFirstByIdReservaAndTipoAndEstado(UUID idReserva, TipoNotificacion tipo,
                                                                EstadoNotificacion estado);

    Page<Notificacion> findByIdReserva(UUID idReserva, Pageable pagina);
}
