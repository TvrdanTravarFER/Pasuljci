package hr.krvnaveza.controller;

import hr.krvnaveza.application.service.AdminService;
import hr.krvnaveza.domain.dto.*;
import hr.krvnaveza.security.PrijavljeniKorisnik;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/korisnici")
    public List<KorisnikResponse> dohvatiKorisnike() {
        return adminService.dohvatiKorisnike();
    }

    @GetMapping("/korisnici/{id}")
    public KorisnikResponse dohvatiKorisnika(@PathVariable Long id) {
        return adminService.dohvatiKorisnika(id);
    }

    @GetMapping("/zahtjevi")
    public List<ZahtjevZaUloguResponse> dohvatiZahtjeve(){
        return adminService.dohvatiZahtjeve();
    }

    @PostMapping("/zahtjevi/{id}/odobri")
    public KorisnikResponse odobriZahtjev(@PathVariable Long id, @RequestBody OdobriUloguRequest req){
        return adminService.odobriZahtjev(id, req);
    }

    @PostMapping("/zahtjevi/{id}/odbij")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void odbijZahtjev(@PathVariable Long id){
        adminService.odbijZahtjev(id);
    }


    @PatchMapping("/korisnici/{id}/aktivnost")
    public KorisnikResponse promijeniAktivnost(@PathVariable Long id, @RequestBody AktivnostKorisnikaRequest req, @AuthenticationPrincipal PrijavljeniKorisnik admin){
        return adminService.promijeniAktivnost(id, admin.userId(), req.aktivan());
    }

    @PostMapping("/centri")
    @ResponseStatus(HttpStatus.CREATED)
    public CentarResponse kreirajCentar(@RequestBody CentarRequest req){
        return adminService.kreirajCentar(req);
    }

    @PutMapping("/centri/{id}")
    public CentarResponse azurirajCentar(@PathVariable Integer id, @RequestBody CentarRequest req){
        return adminService.azurirajCentar(id, req);
    }

    @GetMapping("/pravila-podobnosti")
    public PravilaPodobnostiDto dohvatiPravilaPodobnosti() {
        return adminService.dohvatiPravilaPodobnosti();
    }

    @PutMapping("/pravila-podobnosti")
    public PravilaPodobnostiDto azurirajPravilaPodobnosti(@Valid @RequestBody PravilaPodobnostiDto req) {
        return adminService.azurirajPravilaPodobnosti(req);
    }
}
