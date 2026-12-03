package com.vetsync.mascotas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MascotaServiceTest {

	@Test
	void registraLaMascotaYDevuelveLaGuardada() {
		PetRepository repositorio = mock(PetRepository.class);
		Pet mascota = new Pet(null, "Firulais", "Perro", null, null, true);
		when(repositorio.save(mascota)).thenReturn(mascota);

		assertEquals(mascota, new MascotaService(repositorio).registrar(mascota));
	}

	@Test
	void buscaLaMascotaPorId() {
		PetRepository repositorio = mock(PetRepository.class);
		UUID mascotaId = UUID.randomUUID();
		Pet mascota = new Pet(null, "Firulais", "Perro", null, null, true);
		Optional<Pet> resultadoEsperado = Optional.of(mascota);
		when(repositorio.findById(mascotaId)).thenReturn(resultadoEsperado);

		assertEquals(resultadoEsperado, new MascotaService(repositorio).buscar(mascotaId));
	}

	@Test
	void devuelveVacioCuandoNoEncuentraLaMascota() {
		PetRepository repositorio = mock(PetRepository.class);
		UUID mascotaId = UUID.randomUUID();
		when(repositorio.findById(mascotaId)).thenReturn(Optional.empty());

		assertEquals(Optional.empty(), new MascotaService(repositorio).buscar(mascotaId));
	}

	@Test
	void listaMascotasDeUnDueno() {
		PetRepository repositorio = mock(PetRepository.class);
		UUID duenoId = UUID.randomUUID();
		List<Pet> mascotas = List.of(new Pet(null, "Firulais", "Perro", null, null, true));
		when(repositorio.findByOwnerId(duenoId)).thenReturn(mascotas);

		assertEquals(mascotas, new MascotaService(repositorio).listarPorDueno(duenoId));
	}
}
