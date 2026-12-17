package hr.krvnaveza.domain.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record PodobnostResponse(
        boolean podobanDanas,
        boolean trajnoNepodoban,
        LocalDate sljedeciDatumDarivanja,
        boolean rezerviranjeBlokirano,
        OffsetDateTime blokiranDo,
        boolean profilPotpun,
        String poruka
) {
}
