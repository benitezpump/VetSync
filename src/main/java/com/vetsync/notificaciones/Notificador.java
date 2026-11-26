package com.vetsync.notificaciones;

import java.time.Instant;
import java.util.UUID;

/**
 * Envía notificaciones relacionadas con las citas de una mascota.
 */
public interface Notificador {
	/**
	 * Notifica a la mascota indicada sobre una cita que comienza en el instante especificado.
	 *
	 * @param mascotaId identificador de la mascota que se notificará
	 * @param inicio instante de inicio de la cita
	 */
	void avisar(UUID mascotaId, Instant inicio);
}
