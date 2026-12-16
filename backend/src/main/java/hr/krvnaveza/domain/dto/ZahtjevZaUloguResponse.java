package hr.krvnaveza.domain.dto;

import hr.krvnaveza.domain.enums.Uloga;

public record ZahtjevZaUloguResponse(
        Long id,
        Long userId,
        String ime,
        String prezime,
        String email,
        Uloga trazenaUloga
) {
}
