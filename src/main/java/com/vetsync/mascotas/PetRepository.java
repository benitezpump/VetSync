package com.vetsync.mascotas;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, UUID> {

	/**
	 * Obtiene las mascotas que pertenecen a un dueño.
	 *
	 * @param ownerId identificador del dueño
	 * @return mascotas del dueño
	 */
	List<Pet> findByOwnerId(UUID ownerId);
}
