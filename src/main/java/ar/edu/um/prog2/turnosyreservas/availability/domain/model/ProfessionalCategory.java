package ar.edu.um.prog2.turnosyreservas.availability.domain.model;

import java.time.Instant;

public record ProfessionalCategory(Long id, String name, String description, Boolean enabled, Instant updatedAt) {}
