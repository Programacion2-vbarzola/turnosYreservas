package ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeeklyScheduleListItemResponseDTO(
    Long id,
    String dayOfWeek,
    String startTime,
    String endTime,
    Integer slotDurationMinutes,
    Boolean enabled,
    ProfessionalListItemResponseDTO professional
) {}
