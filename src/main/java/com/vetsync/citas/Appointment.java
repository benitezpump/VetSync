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

	public boolean seTraslapan(Appointment otra) {
		return seTraslapaCon(otra);
	}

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

	public UUID getId() {
		return id;
	}

	public UUID getPetId() {
		return petId;
	}

	public void setPetId(UUID petId) {
		this.petId = petId;
	}

	public Veterinarian getVeterinarian() {
		return veterinarian;
	}

	public void setVeterinarian(Veterinarian veterinarian) {
		this.veterinarian = veterinarian;
	}

	public Instant getStartsAt() {
		return startsAt;
	}

	public void setStartsAt(Instant startsAt) {
		this.startsAt = startsAt;
	}

	public Instant getEndsAt() {
		return endsAt;
	}

	public void setEndsAt(Instant endsAt) {
		this.endsAt = endsAt;
	}

	public AppointmentStatus getStatus() {
		return status;
	}

	public void setStatus(AppointmentStatus status) {
		this.status = status;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
