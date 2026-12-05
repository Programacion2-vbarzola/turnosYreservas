package ar.edu.um.prog2.turnosyreservas.availability.infrastructure.web;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalCategory;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.WeeklyScheduleListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.in.ListProfessionalCategoriesUseCase;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.in.ListProfessionalsUseCase;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.in.ListWeeklySchedulesUseCase;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class CatalogController {

    private final ListProfessionalsUseCase listProfessionalsUseCase;
    private final ListProfessionalCategoriesUseCase listProfessionalCategoriesUseCase;
    private final ListWeeklySchedulesUseCase listWeeklySchedulesUseCase;

    CatalogController(
        ListProfessionalsUseCase listProfessionalsUseCase,
        ListProfessionalCategoriesUseCase listProfessionalCategoriesUseCase,
        ListWeeklySchedulesUseCase listWeeklySchedulesUseCase
    ) {
        this.listProfessionalsUseCase = listProfessionalsUseCase;
        this.listProfessionalCategoriesUseCase = listProfessionalCategoriesUseCase;
        this.listWeeklySchedulesUseCase = listWeeklySchedulesUseCase;
    }

    @GetMapping("/professionals")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<List<ProfessionalDTO>> getProfessionals(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "1000") int size,
        @RequestParam(required = false) String sort
    ) {
        List<ProfessionalDTO> result = listProfessionalsUseCase.list(page, size, sort).stream().map(this::toDTO).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/professional-categories")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<List<CategoryDTO>> getProfessionalCategories(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "1000") int size,
        @RequestParam(required = false) String sort
    ) {
        List<CategoryDTO> result = listProfessionalCategoriesUseCase.list(page, size, sort).stream().map(this::toDTO).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/weekly-schedules")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<List<WeeklyScheduleDTO>> getWeeklySchedules(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "1000") int size,
        @RequestParam(required = false) String sort
    ) {
        List<WeeklyScheduleDTO> result = listWeeklySchedulesUseCase.list(page, size, sort).stream().map(this::toDTO).toList();
        return ResponseEntity.ok(result);
    }

    private CategoryDTO toDTO(ProfessionalCategory category) {
        if (category == null) return null;
        return new CategoryDTO(category.id(), category.name(), category.description(), category.enabled(), category.updatedAt());
    }

    private ProfessionalDTO toDTO(ProfessionalListItem professional) {
        if (professional == null) return null;
        return new ProfessionalDTO(
            professional.id(),
            professional.firstName(),
            professional.lastName(),
            professional.enabled(),
            professional.updatedAt(),
            toDTO(professional.category())
        );
    }

    private WeeklyScheduleDTO toDTO(WeeklyScheduleListItem schedule) {
        return new WeeklyScheduleDTO(
            schedule.id(),
            schedule.dayOfWeek(),
            schedule.startTime(),
            schedule.endTime(),
            schedule.slotDurationMinutes(),
            schedule.enabled(),
            toDTO(schedule.professional())
        );
    }

    record CategoryDTO(Long id, String name, String description, Boolean enabled, Instant updatedAt) {}

    record ProfessionalDTO(Long id, String firstName, String lastName, Boolean enabled, Instant updatedAt, CategoryDTO category) {}

    record WeeklyScheduleDTO(
        Long id,
        String dayOfWeek,
        String startTime,
        String endTime,
        Integer slotDurationMinutes,
        Boolean enabled,
        ProfessionalDTO professional
    ) {}
}
