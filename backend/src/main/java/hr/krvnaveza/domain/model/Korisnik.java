package hr.krvnaveza.domain.model;

import hr.krvnaveza.domain.enums.Spol;
import hr.krvnaveza.domain.enums.Uloga;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Table(name = "appuser")
public class Korisnik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="userid")
    private Long userId;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name="oauthprovider")
    private String oauthProvider;

    @Column(name="oauthsubject")
    private String oauthSubject;

    @Column(name = "firstname", nullable = false)
    private String ime;

    @Column(name ="lastname", nullable = false)
    private String prezime;

    @Column(name="dateofbirth")
    private LocalDate datumRodenja;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "sex", length = 1)
    private Spol spol;

    @Column(name="residence")
    private String mjestoStanovanja;

    @Column(name="phonenumber", length = 16)
    private String brojTelefona;

    @Enumerated(EnumType.STRING)
    @Column(name="role", nullable = false, length = 10)
    private Uloga uloga = Uloga.DONOR;

    @Column(name="isactive", nullable = false)
    private boolean aktivan = true;

    @Column(name="isanonymized", nullable = false)
    private boolean anonimiziran = false;

    protected Korisnik(){}

    public Korisnik(String email, String oauthProvider, String oauthSubject, String ime, String prezime) {
        this.email = email;
        this.oauthProvider = oauthProvider;
        this.oauthSubject = oauthSubject;
        this.ime = ime;
        this.prezime = prezime;
    }

    public void azurirajProfil(String ime, String prezime, LocalDate datumRodenja, Spol spol, String mjestoStanovanja, String brojTelefona){
        this.ime = ime;
        this.prezime = prezime;
        this.datumRodenja = datumRodenja;
        this.spol = spol;
        this.mjestoStanovanja = mjestoStanovanja;
        this.brojTelefona = brojTelefona;
    }

    public void setAktivan(boolean status){
        if (!status){
            this.aktivan = false;
        }
        else {
            if(anonimiziran){
                throw new IllegalStateException("Anonimizirani račun nije moguće aktivirati.");
            }
            this.aktivan = true;
        }
    }

    public void setUloga(Uloga uloga) {
        this.uloga = uloga;
    }

    public Long getUserId() {
        return userId;
    }
    public String getEmail() {
        return email;
    }

    public String getOauthProvider() {
        return oauthProvider;
    }

    public String getOauthSubject() {
        return oauthSubject;
    }

    public String getIme() {
        return ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public LocalDate getDatumRodenja() {
        return datumRodenja;
    }

    public Spol getSpol() {
        return spol;
    }

    public String getMjestoStanovanja() {
        return mjestoStanovanja;
    }

    public String getBrojTelefona() {
        return brojTelefona;
    }

    public Uloga getUloga() {
        return uloga;
    }

    public boolean isAktivan() {
        return aktivan;
    }

    public boolean isAnonimiziran() {
        return anonimiziran;
    }
}
