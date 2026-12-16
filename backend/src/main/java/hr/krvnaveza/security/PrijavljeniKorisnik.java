package hr.krvnaveza.security;

import hr.krvnaveza.domain.enums.Uloga;

public record PrijavljeniKorisnik(
        Long userId,
        String email,
        Uloga uloga
) {
}
