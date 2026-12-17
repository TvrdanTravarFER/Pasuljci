package hr.krvnaveza.domain.dto;

import hr.krvnaveza.domain.enums.KrvnaGrupa;
import hr.krvnaveza.domain.enums.Spol;

import java.time.LocalDate;

public record ProfilResponse(
        Long userId,
        String email,
        String ime,
        String prezime,
        LocalDate datumRodenja,
        Spol spol,
        String mjestoStanovanja,
        String brojTelefona,
        KrvnaGrupa krvnaGrupa,
        boolean krvnaGrupaPotvrdena,
        Double latitude,
        Double longitude,
        boolean profilPotpun
) {
}
