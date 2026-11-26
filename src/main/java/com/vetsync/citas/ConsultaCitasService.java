package com.vetsync.citas;

import java.util.List;
import java.util.UUID;

public class ConsultaCitasService {

	private final AppointmentRepository repositorio;

	public ConsultaCitasService(AppointmentRepository repositorio) {
		this.repositorio = repositorio;
	}

	public List<Appointment> porVeterinario(UUID veterinarioId) {
		return repositorio.findByVeterinarianId(veterinarioId);
	}
}
