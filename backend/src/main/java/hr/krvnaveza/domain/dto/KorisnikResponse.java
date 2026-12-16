package hr.krvnaveza.domain.dto;

import hr.krvnaveza.domain.enums.Uloga;

public record KorisnikResponse(
        Long userId,
        String email,
        String ime,
        String prezime,
        Uloga uloga,
        boolean aktivan
) {
}
