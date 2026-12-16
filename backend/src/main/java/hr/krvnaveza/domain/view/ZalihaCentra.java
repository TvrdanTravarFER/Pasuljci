package hr.krvnaveza.domain.view;

import hr.krvnaveza.domain.converter.KrvnaGrupaConverter;
import hr.krvnaveza.domain.enums.KrvnaGrupa;
import hr.krvnaveza.domain.enums.StatusZalihe;
import hr.krvnaveza.domain.model.Centar;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "CenterBloodStock")
@IdClass(ZalihaCentra.class)
@Immutable
public class ZalihaCentra {
    @Convert(converter = KrvnaGrupaConverter.class)
    @Column(name = "BloodType")
    private KrvnaGrupa kGrupa;

    @Column(name = "quantity")
    private int brojDoza;

    @Column(name = "totalml")
    private int ukupnoMl;

    @Enumerated(EnumType.STRING)
    @Column(name = "StockLevel")
    private StatusZalihe razina;

    @Id
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "centerid")
    private Centar centar;

    @Column(name="LowThreshold")
    private int niskiPrag;

    @Column(name = "CriticalThreshold")
    private int kriticniPrag;

    protected ZalihaCentra(){}

    public ZalihaCentra(KrvnaGrupa kGrupa, Centar centar) {
        this.kGrupa = kGrupa;
        this.centar = centar;
    }


}
