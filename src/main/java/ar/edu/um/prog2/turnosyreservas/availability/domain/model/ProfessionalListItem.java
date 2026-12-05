package ar.edu.um.prog2.turnosyreservas.availability.domain.model;

import java.time.Instant;

public record ProfessionalListItem(
    Long id,
    String firstName,
    String lastName,
    Boolean enabled,
    Instant updatedAt,
    ProfessionalCategory category
) {}
