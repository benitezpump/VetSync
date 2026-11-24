package com.vetsync.notificaciones;

import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificadorLog implements Notificador {

	private static final Logger log = LoggerFactory.getLogger(NotificadorLog.class);

	@Override
	public void avisar(UUID mascotaId, Instant inicio) {
		log.info("Aviso de cita para mascota {} a las {}", mascotaId, inicio);
	}
}
