package hr.krvnaveza.domain.dto;

import hr.krvnaveza.domain.enums.KrvnaGrupa;
import hr.krvnaveza.domain.enums.Spol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record ProfilRequest(
        @NotBlank(message = "Ime je obavezno.")
        String ime,

        @NotBlank(message = "Prezime je obavezno.")
        String prezime,

        @NotNull(message = "Datum rođenja je obavezan.")
        @Past(message = "Datum rođenja mora biti u prošlosti.")
        LocalDate datumRodenja,

        @NotNull(message="Spol je obavezan.")
        Spol spol,

        @NotBlank(message="Mjesto stanovanja je obavezno.")
        String mjestoStanovanja,

        @NotBlank(message="Broj telefona je obavezan.")
        @Pattern(regexp = "^\\+[0-9]{8,15}$", message="Broj telefona mora biti u međunarodnom formatu.")
        String brojTelefona,

        KrvnaGrupa krvnaGrupa,
        Double latitude,
        Double longitude
) {
}
