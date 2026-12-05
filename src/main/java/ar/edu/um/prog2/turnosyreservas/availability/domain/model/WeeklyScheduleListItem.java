package ar.edu.um.prog2.turnosyreservas.availability.domain.model;

public record WeeklyScheduleListItem(
    Long id,
    String dayOfWeek,
    String startTime,
    String endTime,
    Integer slotDurationMinutes,
    Boolean enabled,
    ProfessionalListItem professional
) {}
