package ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProfessionalListItemResponseDTO(
    Long id,
    String firstName,
    String lastName,
    Boolean enabled,
    Instant updatedAt,
    ProfessionalCategoryResponseDTO category
) {}
