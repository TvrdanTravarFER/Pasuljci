package hr.krvnaveza.domain.dto;

import hr.krvnaveza.domain.enums.Uloga;

public record AuthResponse(
        Long userId,
        String email,
        String ime,
        String prezime,
        Uloga uloga,
        boolean profilPotpun
) {
}
