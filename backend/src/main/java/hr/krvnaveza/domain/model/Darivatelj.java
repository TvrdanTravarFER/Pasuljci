package hr.krvnaveza.domain.model;

import hr.krvnaveza.domain.converter.KrvnaGrupaConverter;
import hr.krvnaveza.domain.enums.KrvnaGrupa;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.Objects;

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

    public void setKrvnaGrupa(KrvnaGrupa novaGrupa){
        if (krvnaGrupaPotvrdena && !Objects.equals(krvnaGrupa, novaGrupa)){
            throw new IllegalStateException("Potvrđenu krvnu grupu nije moguće mijenjati.");
        }
        if (!Objects.equals(krvnaGrupa, novaGrupa)){
            this.krvnaGrupa = novaGrupa;
            this.krvnaGrupaPotvrdena = false;
        }
    }

    public void potvrdiKrvnuGrupu(KrvnaGrupa krvnaGrupa){
        if (krvnaGrupa == null){
            throw new IllegalStateException("Krvna grupa mora biti navedena.");
        }
        this.krvnaGrupa = krvnaGrupa;
        this.krvnaGrupaPotvrdena = true;
    }

    public void azurirajPostavkeObavijesti(boolean sms, boolean email, short udaljenostKm){
        if (udaljenostKm<=0){
            throw new IllegalStateException("Udaljenost mora biti veća od nula.");
        }
        this.obavijestiSMS = sms;
        this.obavijestiEmail = email;
        this.maksimalnaUdaljenostKm = udaljenostKm;
    }

    public void azurirajLokaciju(Double latitude, Double longitude){
        if ((latitude == null) != (longitude == null)){
            throw new IllegalArgumentException("Potrebno je navesti obje koordinate.");
        }
        if (latitude != null && (!Double.isFinite(latitude)) || latitude<-90 || latitude>90){
            throw new IllegalArgumentException("Neispravna geografska širina.");
        }
        if (longitude != null && (!Double.isFinite(longitude)) || longitude<-180 || longitude>180){
            throw new IllegalArgumentException("Neispravna geografska dužina.");
        }

        this.latitude = latitude;
        this.longitude = longitude;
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

    public boolean isKrvnaGrupaPotvrdena() {
        return krvnaGrupaPotvrdena;
    }

    public boolean isObavijestiSMS() {
        return obavijestiSMS;
    }

    public boolean isObavijestiEmail() {
        return obavijestiEmail;
    }

    public short getMaksimalnaUdaljenostKm() {
        return maksimalnaUdaljenostKm;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
