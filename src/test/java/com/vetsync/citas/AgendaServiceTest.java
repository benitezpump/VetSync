package com.vetsync.citas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vetsync.notificaciones.Notificador;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ContextConfiguration(classes = AgendaServiceTest.Configuracion.class)
class AgendaServiceTest {

	@Autowired
	private AppointmentRepository repositorio;

	@Autowired
	private VeterinarianRepository veterinarios;

	@Test
	void agendarAvisaConLaMascotaYElInicioDeLaCita() {
		NotificadorFalso notificador = new NotificadorFalso();
		AgendaService agenda = new AgendaService(repositorio, notificador);
		Veterinarian veterinario = veterinarios.save(new Veterinarian("Veterinario", true));
		UUID mascotaId = UUID.randomUUID();
		Instant inicio = Instant.parse("2026-11-24T10:00:00Z");
		Appointment cita = new Appointment(
				mascotaId, veterinario, inicio, inicio.plusSeconds(3600), AppointmentStatus.SCHEDULED, null);

		agenda.agendar(cita);

		assertEquals(List.of(new Aviso(mascotaId, inicio)), notificador.avisos);
	}

	private record Aviso(UUID mascotaId, Instant inicio) {
	}

	private static class NotificadorFalso implements Notificador {
		private final List<Aviso> avisos = new ArrayList<>();

		@Override
		public void avisar(UUID mascotaId, Instant inicio) {
			avisos.add(new Aviso(mascotaId, inicio));
		}
	}

	@SpringBootConfiguration
	@EnableAutoConfiguration
	@EntityScan(basePackageClasses = Appointment.class)
	@EnableJpaRepositories(basePackageClasses = AppointmentRepository.class)
	static class Configuracion {
	}
}
