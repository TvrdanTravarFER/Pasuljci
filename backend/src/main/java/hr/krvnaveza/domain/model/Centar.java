package hr.krvnaveza.domain.model;

import jakarta.persistence.*;

@Entity
@Table(name="center")
public class Centar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "centerid")
    private int centerId;

    @Column(name = "centername", nullable = false)
    private String naziv;

    @Column(name="address", nullable = false)
    private String adresa;

    @Column(name="lat", nullable = false)
    private double latitude;

    @Column(name="lng",nullable = false)
    private double longitude;

    protected Centar(){} // JPA required konstruktor

    public Centar(String naziv, String adresa, double latitude, double longitude) {
        this.naziv = naziv;
        this.adresa = adresa;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void azurirajPodatke(String naziv, String adresa, double latitude, double longitude){
        this.naziv = naziv;
        this.adresa = adresa;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getCenterId() {
        return centerId;
    }

    public String getNaziv() {
        return naziv;
    }

    public String getAdresa() {
        return adresa;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
