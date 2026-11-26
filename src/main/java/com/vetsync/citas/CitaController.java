package com.vetsync.citas;

import java.util.List;
import java.util.UUID;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone endpoints HTTP para programar y consultar citas.
 */
@RestController
@Import(ConsultaCitasService.class)
public class CitaController {

	private final AgendaService agenda;
	private final ConsultaCitasService consultas;

	/**
	 * Crea el controlador con los servicios de programación y consulta de citas.
	 *
	 * @param agenda servicio para programar citas
	 * @param consultas servicio para consultar citas
	 */
	public CitaController(AgendaService agenda, ConsultaCitasService consultas) {
		this.agenda = agenda;
		this.consultas = consultas;
	}

	/**
	 * Programa una cita y la devuelve como recurso creado.
	 *
	 * @param cita cita enviada en el cuerpo de la solicitud
	 * @return la cita programada
	 * @throws CitaEnConflictoException si el veterinario ya tiene una cita que se traslapa;
	 *         el controlador transforma esta excepción en HTTP 409 Conflict
	 */
	@PostMapping("/api/citas")
	@ResponseStatus(HttpStatus.CREATED)
	public Appointment agendar(@RequestBody Appointment cita) {
		agenda.agendar(cita);
		return cita;
	}

	/**
	 * Lista las citas asignadas al veterinario indicado.
	 *
	 * @param veterinarioId identificador del veterinario
	 * @return citas asignadas a ese veterinario
	 */
	@GetMapping("/api/citas")
	public List<Appointment> listar(@RequestParam UUID veterinarioId) {
		return consultas.porVeterinario(veterinarioId);
	}

	/**
	 * Maneja los conflictos al programar citas para que Spring devuelva HTTP 409 Conflict.
	 */
	@ExceptionHandler(CitaEnConflictoException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public void conflicto() {
	}
}
