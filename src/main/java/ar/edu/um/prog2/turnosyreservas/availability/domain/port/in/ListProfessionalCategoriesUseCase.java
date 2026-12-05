package ar.edu.um.prog2.turnosyreservas.availability.domain.port.in;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalCategory;
import java.util.List;

public interface ListProfessionalCategoriesUseCase {
    List<ProfessionalCategory> list(int page, int size, String sort);
}
