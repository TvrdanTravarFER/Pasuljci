package hr.krvnaveza.domain.model;

import hr.krvnaveza.domain.enums.Uloga;
import jakarta.persistence.*;

@Entity
@Table(name="rolerequest")
public class ZahtjevZaUlogu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="requestid")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userid", nullable = false)
    private Korisnik korisnik;

    @Enumerated(EnumType.STRING)
    @Column(name = "requestedrole", nullable = false, length = 10)
    private Uloga trazenaUloga;

    protected ZahtjevZaUlogu() {}

    public ZahtjevZaUlogu(Korisnik korisnik, Uloga trazenaUloga) {
        this.korisnik = korisnik;
        this.trazenaUloga = trazenaUloga;
    }

    public Long getId() {
        return id;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public Uloga getTrazenaUloga() {
        return trazenaUloga;
    }
}
