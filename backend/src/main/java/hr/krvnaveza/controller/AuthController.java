package hr.krvnaveza.controller;

import hr.krvnaveza.application.service.KorisnikService;
import hr.krvnaveza.domain.dto.AuthResponse;
import hr.krvnaveza.domain.model.Korisnik;
import hr.krvnaveza.security.PrijavljeniKorisnik;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final KorisnikService korisnikService;

    public AuthController(KorisnikService korisnikService){
        this.korisnikService = korisnikService;
    }

    private Boolean nijePrazno(String vrijednost) {
        return vrijednost != null && !vrijednost.isBlank();
    }

    @GetMapping("/me")
    public AuthResponse me(@AuthenticationPrincipal PrijavljeniKorisnik principal){
        Korisnik korisnik = korisnikService.dohvatiKorisnika(principal.userId());
        boolean profilPotpun = nijePrazno(korisnik.getIme()) && nijePrazno(korisnik.getPrezime())
                && korisnik.getDatumRodenja() != null && korisnik.getSpol() != null
                && nijePrazno(korisnik.getMjestoStanovanja()) && nijePrazno(korisnik.getBrojTelefona());

        return new AuthResponse(
                korisnik.getUserId(),
                korisnik.getEmail(),
                korisnik.getIme(),
                korisnik.getPrezime(),
                korisnik.getUloga(),
                profilPotpun
        );
    }
}
