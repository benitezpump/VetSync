package com.vetsync.mascotas;

import java.util.List;
import java.util.UUID;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone endpoints HTTP para registrar y consultar mascotas.
 */
@RestController
@Import(MascotaService.class)
public class MascotaController {

	private final MascotaService mascotas;

	/**
	 * Crea el controlador con el servicio de mascotas.
	 *
	 * @param mascotas servicio para registrar y consultar mascotas
	 */
	public MascotaController(MascotaService mascotas) {
		this.mascotas = mascotas;
	}

	/**
	 * Registra una mascota y devuelve el recurso creado.
	 *
	 * @param mascota datos de la mascota enviados en el cuerpo de la solicitud
	 * @return la mascota registrada
	 */
	@PostMapping("/api/mascota")
	@ResponseStatus(HttpStatus.CREATED)
	public Pet registrar(@RequestBody Pet mascota) {
		return mascotas.registrar(mascota);
	}

	/**
	 * Busca una mascota por su identificador.
	 *
	 * @param id identificador de la mascota que se buscará
	 * @return respuesta con la mascota, o HTTP 404 Not Found si no existe
	 */
	@GetMapping("/api/mascotas/{id}")
	public ResponseEntity<Pet> buscar(@PathVariable UUID id) {
		return ResponseEntity.of(mascotas.buscar(id));
	}

	/**
	 * Lista las mascotas de un dueño.
	 *
	 * @param duenoID identificador del dueño
	 * @return mascotas del dueño
	 */
	@GetMapping("/api/mascotas")
	public List<Pet> listarPorDueno(@RequestParam UUID duenoID) {
		return mascotas.listarPorDueno(duenoID);
	}
}
