package ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProfessionalCategoryResponseDTO(Long id, String name, String description, Boolean enabled, Instant updatedAt) {}
