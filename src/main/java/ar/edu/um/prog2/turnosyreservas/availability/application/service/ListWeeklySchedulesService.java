package ar.edu.um.prog2.turnosyreservas.availability.application.service;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.WeeklyScheduleListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.in.ListWeeklySchedulesUseCase;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.out.CatalogServiceClient;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class ListWeeklySchedulesService implements ListWeeklySchedulesUseCase {

    private final CatalogServiceClient catalogServiceClient;

    ListWeeklySchedulesService(CatalogServiceClient catalogServiceClient) {
        this.catalogServiceClient = catalogServiceClient;
    }

    @Override
    public List<WeeklyScheduleListItem> list(int page, int size, String sort) {
        return catalogServiceClient.listWeeklySchedules(page, size, sort);
    }
}
