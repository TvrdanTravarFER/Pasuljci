package hr.krvnaveza.domain.model;

import hr.krvnaveza.domain.converter.KrvnaGrupaConverter;
import hr.krvnaveza.domain.enums.KrvnaGrupa;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name="donor")
public class Darivatelj {

    @Id
    @Column(name = "userid")
    private Long userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "userid")
    private Korisnik korisnik;

    @Convert(converter = KrvnaGrupaConverter.class)
    @Column(name = "bloodtype")
    private KrvnaGrupa krvnaGrupa;

    @Column(name = "noshowcount", nullable = false)
    private Short brojNedolazaka = 0;

    @Column(name = "blockeduntil")
    private OffsetDateTime blokiranDo;

    @Column(name = "BloodTypeVerified")
    private boolean krvnaGrupaPotvrdena;

    @Column(name = "NotifySMS")
    private boolean obavijestiSMS;

    @Column(name = "NotifyEmail")
    private boolean obavijestiEmail;

    @Column(name = "MaxNotifyDistanceKm", nullable = false)
    private short maksimalnaUdaljenostKm = 25;

    @Column(name = "HomeLat")
    private Double latitude;

    @Column(name = "HomeLng")
    private Double longitude;

    protected Darivatelj(){} // JPA required konstruktor

    public Darivatelj(Korisnik korisnik) {
        this.korisnik = korisnik;
        this.brojNedolazaka = 0;
    }

    @PrePersist
    @PreUpdate
    private void provjeriConstraints(){
        if (brojNedolazaka < 0){
            throw new IllegalStateException("Darivatelj ne moze imati manje od 0 nedolazaka");
        }
    }

    public Darivatelj(Long userId, KrvnaGrupa krvnaGrupa, Short brojNedolazaka, OffsetDateTime blokiranDo, Korisnik korisnik) {
        this.userId = userId;
        this.krvnaGrupa = krvnaGrupa;
        this.brojNedolazaka = brojNedolazaka;
        this.blokiranDo = blokiranDo;
        this.korisnik = korisnik;
    }

    public Long getUserId() {
        return userId;
    }

    public KrvnaGrupa getKrvnaGrupa() {
        return krvnaGrupa;
    }

    public Short getBrojNedolazaka() {
        return brojNedolazaka;
    }

    public OffsetDateTime getBlokiranDo() {
        return blokiranDo;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }
}
