package ar.edu.um.prog2.turnosyreservas.availability.domain.port.in;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.WeeklyScheduleListItem;
import java.util.List;

public interface ListWeeklySchedulesUseCase {
    List<WeeklyScheduleListItem> list(int page, int size, String sort);
}
