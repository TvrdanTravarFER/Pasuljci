package hr.krvnaveza.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PravilaPodobnostiDto(
        @NotNull
        @Positive
        Integer minRazmakMuskarci,

        @NotNull
        @Positive
        Integer minRazmakZene,

        @NotNull
        @Positive
        Integer maxDarivanjeMuskarci,

        @NotNull
        @Positive
        Integer maxDarivanjeZene
) {
}
