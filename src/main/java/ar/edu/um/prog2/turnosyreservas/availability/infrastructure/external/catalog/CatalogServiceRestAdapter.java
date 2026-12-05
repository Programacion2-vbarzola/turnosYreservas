package ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog;

import static ar.edu.um.prog2.turnosyreservas.security.SecurityUtils.AUTHORITIES_CLAIM;
import static ar.edu.um.prog2.turnosyreservas.security.SecurityUtils.JWT_ALGORITHM;

import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalCategory;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalInfo;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ProfessionalListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.ScheduleSlot;
import ar.edu.um.prog2.turnosyreservas.availability.domain.model.WeeklyScheduleListItem;
import ar.edu.um.prog2.turnosyreservas.availability.domain.port.out.CatalogServiceClient;
import ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto.ProfessionalCategoryResponseDTO;
import ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto.ProfessionalListItemResponseDTO;
import ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto.ProfessionalResponseDTO;
import ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto.WeeklyScheduleListItemResponseDTO;
import ar.edu.um.prog2.turnosyreservas.availability.infrastructure.external.catalog.dto.WeeklyScheduleResponseDTO;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class CatalogServiceRestAdapter implements CatalogServiceClient {

    private static final Logger LOG = LoggerFactory.getLogger(CatalogServiceRestAdapter.class);

    private final RestClient restClient;
    private final JwtEncoder jwtEncoder;

    public CatalogServiceRestAdapter(
        @Value("${application.catalog-service.base-url:http://localhost:8081}") String baseUrl,
        JwtEncoder jwtEncoder
    ) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.jwtEncoder = jwtEncoder;
    }

    private String mintServiceToken() {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuedAt(now)
            .expiresAt(now.plus(5, ChronoUnit.MINUTES))
            .subject("turnosyreservas-service")
            .claim(AUTHORITIES_CLAIM, "ROLE_SERVICE")
            .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(JWT_ALGORITHM).build(), claims)).getTokenValue();
    }

    @Override
    public Optional<ProfessionalInfo> getProfessional(Long professionalId) {
        try {
            ProfessionalResponseDTO dto = restClient
                .get()
                .uri("/api/professionals/{id}", professionalId)
                .header("Authorization", "Bearer " + mintServiceToken())
                .retrieve()
                .body(ProfessionalResponseDTO.class);
            if (dto == null) return Optional.empty();
            return Optional.of(
                new ProfessionalInfo(
                    dto.getId(),
                    dto.getFirstName(),
                    dto.getLastName(),
                    dto.getCategoryId(),
                    dto.getCategoryName(),
                    dto.isEnabled()
                )
            );
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (Exception e) {
            LOG.error("Error fetching professional {} from catalog service: {}", professionalId, e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<ScheduleSlot> getSlotsForDate(Long professionalId, LocalDate date) {
        try {
            WeeklyScheduleResponseDTO[] schedules = restClient
                .get()
                .uri("/api/weekly-schedules/by-professional?professionalId={id}", professionalId)
                .header("Authorization", "Bearer " + mintServiceToken())
                .retrieve()
                .body(WeeklyScheduleResponseDTO[].class);

            if (schedules == null) return List.of();

            String targetDay = date.getDayOfWeek().name();

            return Arrays.stream(schedules)
                .filter(s -> Boolean.TRUE.equals(s.getEnabled()))
                .filter(s -> targetDay.equals(s.getDayOfWeek()))
                .flatMap(s -> generateSlots(s).stream())
                .toList();
        } catch (Exception e) {
            LOG.error("Error fetching weekly schedules for professional {} on {}: {}", professionalId, date, e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<ProfessionalListItem> listProfessionals(int page, int size, String sort) {
        ProfessionalListItemResponseDTO[] response = restClient
            .get()
            .uri(uriBuilder -> buildPagedUri(uriBuilder, "/api/professionals", page, size, sort, "eagerload", "true"))
            .header("Authorization", "Bearer " + mintServiceToken())
            .retrieve()
            .body(ProfessionalListItemResponseDTO[].class);

        if (response == null) return List.of();
        return Arrays.stream(response).map(this::toProfessionalListItem).toList();
    }

    @Override
    public List<ProfessionalCategory> listCategories(int page, int size, String sort) {
        ProfessionalCategoryResponseDTO[] response = restClient
            .get()
            .uri(uriBuilder -> buildPagedUri(uriBuilder, "/api/professional-categories", page, size, sort, null, null))
            .header("Authorization", "Bearer " + mintServiceToken())
            .retrieve()
            .body(ProfessionalCategoryResponseDTO[].class);

        if (response == null) return List.of();
        return Arrays.stream(response).map(this::toProfessionalCategory).toList();
    }

    @Override
    public List<WeeklyScheduleListItem> listWeeklySchedules(int page, int size, String sort) {
        WeeklyScheduleListItemResponseDTO[] response = restClient
            .get()
            .uri(uriBuilder -> buildPagedUri(uriBuilder, "/api/weekly-schedules", page, size, sort, "eagerload", "true"))
            .header("Authorization", "Bearer " + mintServiceToken())
            .retrieve()
            .body(WeeklyScheduleListItemResponseDTO[].class);

        if (response == null) return List.of();
        return Arrays.stream(response).map(this::toWeeklyScheduleListItem).toList();
    }

    private java.net.URI buildPagedUri(
        org.springframework.web.util.UriBuilder uriBuilder,
        String path,
        int page,
        int size,
        String sort,
        String extraParamName,
        String extraParamValue
    ) {
        uriBuilder.path(path).queryParam("page", page).queryParam("size", size);
        if (sort != null && !sort.isBlank()) {
            uriBuilder.queryParam("sort", sort);
        }
        if (extraParamName != null) {
            uriBuilder.queryParam(extraParamName, extraParamValue);
        }
        return uriBuilder.build();
    }

    private ProfessionalCategory toProfessionalCategory(ProfessionalCategoryResponseDTO dto) {
        if (dto == null) return null;
        return new ProfessionalCategory(dto.id(), dto.name(), dto.description(), dto.enabled(), dto.updatedAt());
    }

    private ProfessionalListItem toProfessionalListItem(ProfessionalListItemResponseDTO dto) {
        if (dto == null) return null;
        return new ProfessionalListItem(
            dto.id(),
            dto.firstName(),
            dto.lastName(),
            dto.enabled(),
            dto.updatedAt(),
            toProfessionalCategory(dto.category())
        );
    }

    private WeeklyScheduleListItem toWeeklyScheduleListItem(WeeklyScheduleListItemResponseDTO dto) {
        return new WeeklyScheduleListItem(
            dto.id(),
            dto.dayOfWeek(),
            dto.startTime(),
            dto.endTime(),
            dto.slotDurationMinutes(),
            dto.enabled(),
            toProfessionalListItem(dto.professional())
        );
    }

    private List<ScheduleSlot> generateSlots(WeeklyScheduleResponseDTO schedule) {
        List<ScheduleSlot> slots = new ArrayList<>();
        LocalTime start = LocalTime.parse(schedule.getStartTime());
        LocalTime end = LocalTime.parse(schedule.getEndTime());
        int durationMinutes = schedule.getSlotDurationMinutes();

        LocalTime slotStart = start;
        while (true) {
            LocalTime slotEnd = slotStart.plusMinutes(durationMinutes);
            if (slotEnd.isAfter(end)) break;
            slots.add(new ScheduleSlot(slotStart, slotEnd));
            slotStart = slotEnd;
        }
        return slots;
    }
}
