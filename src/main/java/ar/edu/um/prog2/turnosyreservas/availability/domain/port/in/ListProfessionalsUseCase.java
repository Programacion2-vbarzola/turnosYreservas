package ar.edu.um.prog2.turnosyreservas.availability.domain.port.in;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalListItem;
import java.util.List;

public interface ListProfessionalsUseCase {
    List<ProfessionalListItem> list(int page, int size, String sort);
}
