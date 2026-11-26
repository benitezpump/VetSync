package com.vetsync.citas;

import jakarta.persistence.Column;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Representa una cita de una mascota con un veterinario durante un intervalo de tiempo.
 */
@Entity
@Table(
		name = "appointments",
		indexes = {
			@Index(name = "idx_appointments_veterinarian_starts_at", columnList = "veterinarian_id, starts_at"),
			@Index(name = "idx_appointments_pet_starts_at", columnList = "pet_id, starts_at")
		},
		check = @CheckConstraint(
				name = "ck_appointments_time_range",
				constraint = "ends_at > starts_at"))
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "pet_id", nullable = false)
	private UUID petId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "veterinarian_id", nullable = false)
	private Veterinarian veterinarian;

	@Column(name = "starts_at", nullable = false)
	private Instant startsAt;

	@Column(name = "ends_at", nullable = false)
	private Instant endsAt;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private AppointmentStatus status;

	@Column(name = "reason", columnDefinition = "text")
	private String reason;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Appointment() {
	}

	/**
	 * Crea una cita con la mascota, el veterinario, el intervalo de tiempo, el estado y el motivo indicados.
	 *
	 * @param petId identificador de la mascota que asistirá a la cita
	 * @param veterinarian veterinario asignado a la cita
	 * @param startsAt instante de inicio de la cita
	 * @param endsAt instante de fin de la cita
	 * @param status estado de la cita
	 * @param reason motivo de la cita, o {@code null} si no se especifica
	 */
	public Appointment(
			UUID petId,
			Veterinarian veterinarian,
			Instant startsAt,
			Instant endsAt,
			AppointmentStatus status,
			String reason) {
		this.petId = petId;
		this.veterinarian = veterinarian;
		this.startsAt = startsAt;
		this.endsAt = endsAt;
		this.status = status;
		this.reason = reason;
	}

	/**
	 * Indica si esta cita se traslapa con otra asignada al mismo veterinario.
	 *
	 * @param otra cita que se comparará con esta
	 * @return {@code true} si las citas se traslapan; {@code false} en caso contrario
	 */
	public boolean seTraslapan(Appointment otra) {
		return seTraslapaCon(otra);
	}

	/**
	 * Indica si esta cita se traslapa con otra asignada al mismo veterinario.
	 *
	 * @param otraCita cita que se comparará con esta
	 * @return {@code true} si las citas se traslapan; {@code false} en caso contrario
	 */
	public boolean seTraslapaCon(Appointment otraCita) {
		boolean mismoVeterinario = veterinarian == otraCita.veterinarian
				|| (veterinarian.getId() != null && veterinarian.getId().equals(otraCita.veterinarian.getId()));
		if (!mismoVeterinario) {
			return false;
		}

		boolean empiezaAntesDelFinDeLaOtra = startsAt.isBefore(otraCita.endsAt);
		return empiezaAntesDelFinDeLaOtra && otraCita.startsAt.isBefore(endsAt);
	}

	@PrePersist
	void setCreationTimestamps() {
		Instant now = Instant.now();
		if (createdAt == null) {
			createdAt = now;
		}
		updatedAt = now;
	}

	@PreUpdate
	void setUpdateTimestamp() {
		updatedAt = Instant.now();
	}

	/**
	 * Devuelve el identificador de la cita.
	 *
	 * @return identificador de la cita, o {@code null} antes de persistirla
	 */
	public UUID getId() {
		return id;
	}

	/**
	 * Devuelve el identificador de la mascota que asistirá a la cita.
	 *
	 * @return identificador de la mascota
	 */
	public UUID getPetId() {
		return petId;
	}

	/**
	 * Establece el identificador de la mascota que asistirá a la cita.
	 *
	 * @param petId identificador de la mascota
	 */
	public void setPetId(UUID petId) {
		this.petId = petId;
	}

	/**
	 * Devuelve el veterinario asignado a la cita.
	 *
	 * @return veterinario asignado
	 */
	public Veterinarian getVeterinarian() {
		return veterinarian;
	}

	/**
	 * Establece el veterinario asignado a la cita.
	 *
	 * @param veterinarian veterinario que se asignará
	 */
	public void setVeterinarian(Veterinarian veterinarian) {
		this.veterinarian = veterinarian;
	}

	/**
	 * Devuelve el instante de inicio de la cita.
	 *
	 * @return instante de inicio de la cita
	 */
	public Instant getStartsAt() {
		return startsAt;
	}

	/**
	 * Establece el instante de inicio de la cita.
	 *
	 * @param startsAt instante de inicio de la cita
	 */
	public void setStartsAt(Instant startsAt) {
		this.startsAt = startsAt;
	}

	/**
	 * Devuelve el instante de fin de la cita.
	 *
	 * @return instante de fin de la cita
	 */
	public Instant getEndsAt() {
		return endsAt;
	}

	/**
	 * Establece el instante de fin de la cita.
	 *
	 * @param endsAt instante de fin de la cita
	 */
	public void setEndsAt(Instant endsAt) {
		this.endsAt = endsAt;
	}

	/**
	 * Devuelve el estado de la cita.
	 *
	 * @return estado de la cita
	 */
	public AppointmentStatus getStatus() {
		return status;
	}

	/**
	 * Establece el estado de la cita.
	 *
	 * @param status estado de la cita
	 */
	public void setStatus(AppointmentStatus status) {
		this.status = status;
	}

	/**
	 * Devuelve el motivo de la cita.
	 *
	 * @return motivo de la cita, o {@code null} si no se especifica
	 */
	public String getReason() {
		return reason;
	}

	/**
	 * Establece el motivo de la cita.
	 *
	 * @param reason motivo de la cita, o {@code null} si no se especifica
	 */
	public void setReason(String reason) {
		this.reason = reason;
	}

	/**
	 * Devuelve el instante en que se creó la cita.
	 *
	 * @return instante de creación, o {@code null} antes de persistir la cita
	 */
	public Instant getCreatedAt() {
		return createdAt;
	}

	/**
	 * Devuelve el instante de la última actualización de la cita.
	 *
	 * @return instante de la última actualización, o {@code null} antes de persistir la cita
	 */
	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
