package com.vetsync.citas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CitaController.class)
@ContextConfiguration(classes = CitaControllerTest.Configuracion.class)
class CitaControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private AgendaService agenda;

	@MockitoBean
	private AppointmentRepository repositorio;

	@Test
	void agendarDevuelveLaCitaCreada() throws Exception {
		UUID mascotaId = UUID.randomUUID();
		UUID veterinarioId = UUID.randomUUID();

		mvc.perform(post("/api/citas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(citaJson(mascotaId, veterinarioId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.petId").value(mascotaId.toString()))
				.andExpect(jsonPath("$.veterinarian.id").value(veterinarioId.toString()))
				.andExpect(jsonPath("$.startsAt").value("2026-11-24T10:00:00Z"))
				.andExpect(jsonPath("$.endsAt").value("2026-11-24T11:00:00Z"))
				.andExpect(jsonPath("$.status").value("SCHEDULED"))
				.andExpect(jsonPath("$.reason").value("Revision"));

		ArgumentCaptor<Appointment> cita = ArgumentCaptor.forClass(Appointment.class);
		verify(agenda).agendar(cita.capture());
		assertEquals(mascotaId, cita.getValue().getPetId());
		assertEquals(veterinarioId, cita.getValue().getVeterinarian().getId());
		assertEquals(Instant.parse("2026-11-24T10:00:00Z"), cita.getValue().getStartsAt());
		assertEquals(Instant.parse("2026-11-24T11:00:00Z"), cita.getValue().getEndsAt());
	}

	@Test
	void agendarEnConflictoDevuelve409() throws Exception {
		doThrow(new CitaEnConflictoException()).when(agenda).agendar(any(Appointment.class));

		mvc.perform(post("/api/citas")
				.contentType(MediaType.APPLICATION_JSON)
				.content(citaJson(UUID.randomUUID(), UUID.randomUUID())))
				.andExpect(status().isConflict());

		verify(agenda).agendar(any(Appointment.class));
	}

	@Test
	void listarDevuelveLasCitasDelVeterinarioSolicitado() throws Exception {
		UUID veterinarioId = UUID.randomUUID();
		UUID mascotaId = UUID.randomUUID();
		UUID citaId = UUID.randomUUID();
		Veterinarian veterinario = new Veterinarian("Veterinario", true);
		ReflectionTestUtils.setField(veterinario, "id", veterinarioId);
		Appointment cita = new Appointment(mascotaId, veterinario,
				Instant.parse("2026-11-24T10:00:00Z"), Instant.parse("2026-11-24T11:00:00Z"),
				AppointmentStatus.SCHEDULED, "Revision");
		ReflectionTestUtils.setField(cita, "id", citaId);
		when(repositorio.findByVeterinarianId(veterinarioId)).thenReturn(List.of(cita));

		mvc.perform(get("/api/citas").param("veterinarioId", veterinarioId.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(citaId.toString()))
				.andExpect(jsonPath("$[0].petId").value(mascotaId.toString()))
				.andExpect(jsonPath("$[0].veterinarian.id").value(veterinarioId.toString()));

		verify(repositorio).findByVeterinarianId(veterinarioId);
	}

	private String citaJson(UUID mascotaId, UUID veterinarioId) {
		return """
				{
				  "petId": "%s",
				  "veterinarian": {"id": "%s"},
				  "startsAt": "2026-11-24T10:00:00Z",
				  "endsAt": "2026-11-24T11:00:00Z",
				  "status": "SCHEDULED",
				  "reason": "Revision"
				}
				""".formatted(mascotaId, veterinarioId);
	}

	@SpringBootConfiguration
	@EnableAutoConfiguration
	@Import(CitaController.class)
	static class Configuracion {
	}
}
