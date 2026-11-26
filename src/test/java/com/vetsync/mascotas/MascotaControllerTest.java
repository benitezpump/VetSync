package com.vetsync.mascotas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.Optional;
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

@WebMvcTest(MascotaController.class)
@ContextConfiguration(classes = MascotaControllerTest.Configuracion.class)
class MascotaControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private PetRepository repositorio;

	@Test
	void registrarDevuelveLaMascotaCreada() throws Exception {
		UUID duenoId = UUID.randomUUID();
		UUID mascotaId = UUID.randomUUID();
		Pet mascota = mascota(duenoId, mascotaId);
		when(repositorio.save(any(Pet.class))).thenReturn(mascota);

		mvc.perform(post("/api/mascota")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "owner": {"id": "%s"},
						  "name": "Luna",
						  "species": "Perro",
						  "breed": "Mestizo",
						  "birthDate": "2020-05-01",
						  "active": true
						}
						""".formatted(duenoId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(mascotaId.toString()))
				.andExpect(jsonPath("$.owner.id").value(duenoId.toString()))
				.andExpect(jsonPath("$.name").value("Luna"))
				.andExpect(jsonPath("$.species").value("Perro"));

		ArgumentCaptor<Pet> registrada = ArgumentCaptor.forClass(Pet.class);
		verify(repositorio).save(registrada.capture());
		assertEquals(duenoId, registrada.getValue().getOwner().getId());
		assertEquals("Luna", registrada.getValue().getName());
		assertEquals("Perro", registrada.getValue().getSpecies());
		assertEquals(LocalDate.parse("2020-05-01"), registrada.getValue().getBirthDate());
	}

	@Test
	void buscarPorIdDevuelveLaMascota() throws Exception {
		UUID duenoId = UUID.randomUUID();
		UUID mascotaId = UUID.randomUUID();
		when(repositorio.findById(mascotaId)).thenReturn(Optional.of(mascota(duenoId, mascotaId)));

		mvc.perform(get("/api/mascotas/{id}", mascotaId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(mascotaId.toString()))
				.andExpect(jsonPath("$.owner.id").value(duenoId.toString()))
				.andExpect(jsonPath("$.name").value("Luna"))
				.andExpect(jsonPath("$.species").value("Perro"));

		verify(repositorio).findById(mascotaId);
	}

	private Pet mascota(UUID duenoId, UUID mascotaId) {
		Owner dueno = new Owner("Dueno", "dueno@example.com", null);
		ReflectionTestUtils.setField(dueno, "id", duenoId);
		Pet mascota = new Pet(dueno, "Luna", "Perro", "Mestizo", LocalDate.parse("2020-05-01"), true);
		ReflectionTestUtils.setField(mascota, "id", mascotaId);
		return mascota;
	}

	@SpringBootConfiguration
	@EnableAutoConfiguration
	@Import(MascotaController.class)
	static class Configuracion {
	}
}
