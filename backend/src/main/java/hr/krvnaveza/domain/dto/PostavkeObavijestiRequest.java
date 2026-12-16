package hr.krvnaveza.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PostavkeObavijestiRequest(
        @NotNull
        Boolean sms,

        @NotNull
        Boolean email,

        @NotNull
        @Positive
        Short maksimalnaUdaljenostKm
) {
}
