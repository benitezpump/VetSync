package com.vetsync.mascotas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
		name = "medical_records",
		indexes = @Index(name = "idx_medical_records_pet_occurred_at", columnList = "pet_id, occurred_at"))
public class MedicalRecord {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "pet_id", nullable = false)
	private Pet pet;

	@Column(name = "occurred_at", nullable = false)
	private Instant occurredAt;

	@Column(name = "record_type", nullable = false)
	private String recordType;

	@Column(name = "summary", nullable = false, columnDefinition = "text")
	private String summary;

	@Column(name = "diagnosis", columnDefinition = "text")
	private String diagnosis;

	@Column(name = "treatment", columnDefinition = "text")
	private String treatment;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected MedicalRecord() {
	}

	public MedicalRecord(
			Pet pet,
			Instant occurredAt,
			String recordType,
			String summary,
			String diagnosis,
			String treatment) {
		this.pet = pet;
		this.occurredAt = occurredAt;
		this.recordType = recordType;
		this.summary = summary;
		this.diagnosis = diagnosis;
		this.treatment = treatment;
	}

	@PrePersist
	void setCreationTimestamp() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public Pet getPet() {
		return pet;
	}

	public void setPet(Pet pet) {
		this.pet = pet;
	}

	public Instant getOccurredAt() {
		return occurredAt;
	}

	public void setOccurredAt(Instant occurredAt) {
		this.occurredAt = occurredAt;
	}

	public String getRecordType() {
		return recordType;
	}

	public void setRecordType(String recordType) {
		this.recordType = recordType;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getDiagnosis() {
		return diagnosis;
	}

	public void setDiagnosis(String diagnosis) {
		this.diagnosis = diagnosis;
	}

	public String getTreatment() {
		return treatment;
	}

	public void setTreatment(String treatment) {
		this.treatment = treatment;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
