package com.vetsync.citas;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AppointmentTest {

	private final Veterinarian veterinarian = new Veterinarian("Veterinario", true);

	@Test
	void citasDelMismoVeterinarioConHorariosEncimadosChocan() {
		Appointment primera = cita(veterinarian, "2026-11-24T10:00:00Z", "2026-11-24T11:00:00Z");
		Appointment segunda = cita(veterinarian, "2026-11-24T10:30:00Z", "2026-11-24T11:30:00Z");

		assertAll(
				() -> assertTrue(primera.seTraslapan(segunda)),
				() -> assertTrue(segunda.seTraslapan(primera)));
	}

	@Test
	void citasContiguasNoChocan() {
		Appointment primera = cita(veterinarian, "2026-11-24T10:00:00Z", "2026-11-24T11:00:00Z");
		Appointment segunda = cita(veterinarian, "2026-11-24T11:00:00Z", "2026-11-24T12:00:00Z");

		assertAll(
				() -> assertFalse(primera.seTraslapan(segunda)),
				() -> assertFalse(segunda.seTraslapan(primera)));
	}

	@Test
	void citasDeDistintosVeterinariosALaMismaHoraNoChocan() {
		Veterinarian otroVeterinario = new Veterinarian("Otro veterinario", true);
		Appointment primera = cita(veterinarian, "2026-11-24T10:00:00Z", "2026-11-24T11:00:00Z");
		Appointment segunda = cita(otroVeterinario, "2026-11-24T10:00:00Z", "2026-11-24T11:00:00Z");

		assertAll(
				() -> assertFalse(primera.seTraslapan(segunda)),
				() -> assertFalse(segunda.seTraslapan(primera)));
	}

	@Test
	void citaDentroDeOtraDelMismoVeterinarioChoca() {
		Appointment exterior = cita(veterinarian, "2026-11-24T10:00:00Z", "2026-11-24T12:00:00Z");
		Appointment interior = cita(veterinarian, "2026-11-24T10:30:00Z", "2026-11-24T11:00:00Z");

		assertAll(
				() -> assertTrue(exterior.seTraslapan(interior)),
				() -> assertTrue(interior.seTraslapan(exterior)));
	}

	private Appointment cita(Veterinarian vet, String inicio, String fin) {
		return new Appointment(
				UUID.randomUUID(), vet, Instant.parse(inicio), Instant.parse(fin), AppointmentStatus.SCHEDULED, null);
	}
}
