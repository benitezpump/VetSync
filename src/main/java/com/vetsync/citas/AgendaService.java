package com.vetsync.citas;

import com.vetsync.notificaciones.Notificador;
import org.springframework.stereotype.Service;

/**
 * Coordina la programación de citas, la comprobación de traslapes, la persistencia y las notificaciones.
 */
@Service
public class AgendaService {

	private final AppointmentRepository repositorio;
	private final Notificador notificador;

	/**
	 * Crea el servicio con el repositorio de citas y el proveedor de notificaciones indicados.
	 *
	 * @param repositorio repositorio para buscar y guardar citas
	 * @param notificador proveedor que notifica a la mascota sobre una cita programada
	 */
	public AgendaService(AppointmentRepository repositorio, Notificador notificador) {
		this.repositorio = repositorio;
		this.notificador = notificador;
	}

	/**
	 * Programa una cita si no se traslapa con otra cita del mismo veterinario.
	 *
	 * @param cita cita que se programará
	 * @throws CitaEnConflictoException si el veterinario ya tiene una cita que se traslapa
	 */
	public void agendar(Appointment cita) {
		if (repositorio.findByVeterinarianId(cita.getVeterinarian().getId()).stream()
				.anyMatch(existente -> existente.seTraslapaCon(cita))) {
			throw new CitaEnConflictoException();
		}
		repositorio.save(cita);
		notificador.avisar(cita.getPetId(), cita.getStartsAt());
	}
}
