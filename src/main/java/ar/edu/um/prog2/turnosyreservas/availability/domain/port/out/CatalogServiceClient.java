package ar.edu.um.prog2.turnosyreservas.availability.domain.port.out;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalCategory;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalInfo;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ScheduleSlot;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.WeeklyScheduleListItem;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CatalogServiceClient {
    Optional<ProfessionalInfo> getProfessional(Long professionalId);
    List<ScheduleSlot> getSlotsForDate(Long professionalId, LocalDate date);
    List<ProfessionalListItem> listProfessionals(int page, int size, String sort);
    List<ProfessionalCategory> listCategories(int page, int size, String sort);
    List<WeeklyScheduleListItem> listWeeklySchedules(int page, int size, String sort);
}
