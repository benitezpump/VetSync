package com.vetsync.citas;

import com.vetsync.notificaciones.Notificador;

public class AgendaService {

	private final AppointmentRepository repositorio;
	private final Notificador notificador;

	public AgendaService(AppointmentRepository repositorio, Notificador notificador) {
		this.repositorio = repositorio;
		this.notificador = notificador;
	}

	public void agendar(Appointment cita) {
		repositorio.save(cita);
		notificador.avisar(cita.getPetId(), cita.getStartsAt());
	}
}
