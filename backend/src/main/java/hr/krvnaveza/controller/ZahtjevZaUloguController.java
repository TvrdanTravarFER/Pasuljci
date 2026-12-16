package hr.krvnaveza.controller;

import hr.krvnaveza.application.service.ZahtjevZaUloguService;
import hr.krvnaveza.domain.dto.ZahtjevZaUloguRequest;
import hr.krvnaveza.domain.dto.ZahtjevZaUloguResponse;
import hr.krvnaveza.security.PrijavljeniKorisnik;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/zahtjevi-za-ulogu")
@PreAuthorize("hasRole('DONOR')")
public class ZahtjevZaUloguController {
    private final ZahtjevZaUloguService zahtjevZaUloguService;

    public ZahtjevZaUloguController(ZahtjevZaUloguService zahtjevZaUloguService) {
        this.zahtjevZaUloguService = zahtjevZaUloguService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZahtjevZaUloguResponse podnesiZahtjev(@AuthenticationPrincipal PrijavljeniKorisnik korisnik, @RequestBody ZahtjevZaUloguRequest req){
        return zahtjevZaUloguService.podnesiZahtjev(korisnik.userId(), req.uloga());
    }
}
