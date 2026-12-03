package com.vetsync.mascotas;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class MascotaService {

	private final PetRepository repositorio;

	public MascotaService(PetRepository repositorio) {
		this.repositorio = repositorio;
	}

	public Pet registrar(Pet mascota) {
		return repositorio.save(mascota);
	}

	public Optional<Pet> buscar(UUID id) {
		return repositorio.findById(id);
	}

	/**
	 * Lista las mascotas de un dueño.
	 *
	 * @param duenoId identificador del dueño
	 * @return mascotas del dueño
	 */
	public List<Pet> listarPorDueno(UUID duenoId) {
		return repositorio.findByOwnerId(duenoId);
	}
}
