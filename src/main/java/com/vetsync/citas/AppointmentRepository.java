package com.vetsync.citas;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
	List<Appointment> findByVeterinarianId(UUID veterinarianId);
}
