package com.vetsync.notificaciones;

import java.time.Instant;
import java.util.UUID;

public interface Notificador {
	void avisar(UUID mascotaId, Instant inicio);
}
