package ar.edu.um.prog2.turnosyreservas.availability.application.service;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.in.ListProfessionalsUseCase;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.out.CatalogServiceClient;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class ListProfessionalsService implements ListProfessionalsUseCase {

    private final CatalogServiceClient catalogServiceClient;

    ListProfessionalsService(CatalogServiceClient catalogServiceClient) {
        this.catalogServiceClient = catalogServiceClient;
    }

    @Override
    public List<ProfessionalListItem> list(int page, int size, String sort) {
        return catalogServiceClient.listProfessionals(page, size, sort);
    }
}
