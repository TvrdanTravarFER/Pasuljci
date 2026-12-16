package hr.krvnaveza.domain.model;

import jakarta.persistence.*;

@Entity
@Table(name="staff")
public class DjelatnikCentra {

    @Id
    @Column(name = "userid")
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userid")
    private Korisnik korisnik;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "centerid", nullable = false)
    private Centar centar;

    protected DjelatnikCentra(){} // JPA required konstruktor

    public DjelatnikCentra(Korisnik korisnik, Centar centar) {
        this.korisnik = korisnik;
        this.centar = centar;
    }

    public Long getUserId() {
        return userId;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public Centar getCentar() {
        return centar;
    }

    public void promijeniCentar(Centar centar) {
        this.centar = centar;
    }
}
