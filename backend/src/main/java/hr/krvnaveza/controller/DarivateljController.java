package hr.krvnaveza.controller;

import hr.krvnaveza.application.service.DarivateljService;
import hr.krvnaveza.domain.dto.PostavkeObavijestiRequest;
import hr.krvnaveza.domain.dto.PostavkeObavijestiResponse;
import hr.krvnaveza.domain.dto.ProfilRequest;
import hr.krvnaveza.domain.dto.ProfilResponse;
import hr.krvnaveza.security.PrijavljeniKorisnik;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profil")
@PreAuthorize("hasRole('DONOR')")
public class DarivateljController {
    private final DarivateljService darivateljService;

    public DarivateljController(DarivateljService darivateljService) {
        this.darivateljService = darivateljService;
    }

    @GetMapping
    public ProfilResponse dohvatiProfil(@AuthenticationPrincipal PrijavljeniKorisnik korisnik){
        return darivateljService.dohvatiProfil(korisnik.userId());
    }

    @PutMapping
    public ProfilResponse azurirajProfil(@AuthenticationPrincipal PrijavljeniKorisnik korisnik, @Valid @RequestBody ProfilRequest req){
        return darivateljService.azurirajProfil(korisnik.userId(), req);
    }

    @GetMapping("/obavijesti")
    public PostavkeObavijestiResponse dohvatiPostavke(@AuthenticationPrincipal PrijavljeniKorisnik korisnik){
        return darivateljService.dohvatiPostavke(korisnik.userId());
    }

    @PutMapping("/obavijesti")
    public PostavkeObavijestiResponse azurirajPostavke(@AuthenticationPrincipal PrijavljeniKorisnik korisnik, @Valid @RequestBody PostavkeObavijestiRequest req){
        return darivateljService.azurirajPostavke(korisnik.userId(), req);
    }
}
