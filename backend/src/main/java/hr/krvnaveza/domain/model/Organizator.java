package hr.krvnaveza.domain.model;

import jakarta.persistence.*;

@Entity
@Table(name = "organizator")
public class Organizator {

    @Id
    @Column(name="userid")
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userid")
    private Korisnik korisnik;

    @Column(name = "organizationname", nullable = false)
    private String nazivOrganizacije;

    protected Organizator(){}

    public Organizator(Korisnik korisnik, String nazivOrganizacije) {
        this.korisnik = korisnik;
        this.nazivOrganizacije = nazivOrganizacije;
    }

    public Long getUserId() {
        return userId;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public String getNazivOrganizacije() {
        return nazivOrganizacije;
    }

    public void setNazivOrganizacije(String nazivOrganizacije) {
        this.nazivOrganizacije = nazivOrganizacije;
    }
}
