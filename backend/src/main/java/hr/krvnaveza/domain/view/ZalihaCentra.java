package hr.krvnaveza.domain.view;

import hr.krvnaveza.domain.converter.KrvnaGrupaConverter;
import hr.krvnaveza.domain.enums.KrvnaGrupa;
import hr.krvnaveza.domain.enums.StatusZalihe;
import hr.krvnaveza.domain.model.Centar;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "CenterBloodStock")
@IdClass(ZalihaCentraId.class)
@Immutable
public class ZalihaCentra {
    @Id
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "centerid")
    private Centar centar;

    @Id
    @Column(name = "BloodType", length = 3)
    private String krvnaGrupa;

    @Column(name = "quantity")
    private int brojDoza;

    @Column(name = "totalml")
    private int ukupnoMl;

    @Enumerated(EnumType.STRING)
    @Column(name = "StockLevel")
    private StatusZalihe razina;

    @Column(name="LowThreshold")
    private int niskiPrag;

    @Column(name = "CriticalThreshold")
    private int kriticniPrag;

    protected ZalihaCentra(){}

    public ZalihaCentra(KrvnaGrupa kGrupa, Centar centar) {
        this.krvnaGrupa = new KrvnaGrupaConverter().convertToDatabaseColumn(kGrupa);
        this.centar = centar;
    }

    public Centar getCentar() {
        return centar;
    }

    public KrvnaGrupa getKrvnaGrupa() {
        return new KrvnaGrupaConverter().convertToEntityAttribute(krvnaGrupa);
    }

    public int getBrojDoza() {
        return brojDoza;
    }

    public int getUkupnoMl() {
        return ukupnoMl;
    }

    public StatusZalihe getRazina() {
        return razina;
    }

    public int getNiskiPrag() {
        return niskiPrag;
    }

    public int getKriticniPrag() {
        return kriticniPrag;
    }
}
