package hr.krvnaveza.domain.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;

import java.io.Serializable;
import java.time.LocalTime;
import java.time.OffsetTime;

@Entity
@Table(name = "centerworktime")      // ova tablica
@IdClass(RadnoVrijeme.Kljuc.class)   // ključ ima dva dijela
public class RadnoVrijeme {

    public record Kljuc(int centerId, short dan) implements Serializable {}

    @Id
    @Column(name = "centerid")
    private int centerId;

    @Id
    @Column(name = "dayofweek")
    private short dan;

    @Column(name = "workstart", columnDefinition = "timetz")
    @ColumnTransformer(read = "cast(workstart as time)", write = "cast(? as time)")
    private LocalTime pocetak;

    @Column(name = "workend", columnDefinition = "timetz")
    @ColumnTransformer(read = "cast(workend as time)", write = "cast(? as time)")
    private LocalTime kraj;

    protected RadnoVrijeme() {}      // Spring ga traži

    public short getDan() { return dan; }
    public LocalTime  getPocetak() { return pocetak; }
    public LocalTime  getKraj() { return kraj; }
}
