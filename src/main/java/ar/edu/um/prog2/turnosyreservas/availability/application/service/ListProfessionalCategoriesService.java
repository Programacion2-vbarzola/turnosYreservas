package ar.edu.um.prog2.turnosyreservas.availability.application.service;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalCategory;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.in.ListProfessionalCategoriesUseCase;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.out.CatalogServiceClient;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class ListProfessionalCategoriesService implements ListProfessionalCategoriesUseCase {

    private final CatalogServiceClient catalogServiceClient;

    ListProfessionalCategoriesService(CatalogServiceClient catalogServiceClient) {
        this.catalogServiceClient = catalogServiceClient;
    }

    @Override
    public List<ProfessionalCategory> list(int page, int size, String sort) {
        return catalogServiceClient.listCategories(page, size, sort);
    }
}
