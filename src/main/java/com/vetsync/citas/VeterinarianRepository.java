package com.vetsync.citas;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeterinarianRepository extends JpaRepository<Veterinarian, UUID> {
}
