package hr.krvnaveza.domain.view;

import hr.krvnaveza.domain.enums.KrvnaGrupa;

import java.io.Serializable;
import java.util.Objects;

public class ZalihaCentraId implements Serializable {
    private Integer centar;
    private String krvnaGrupa;

    public ZalihaCentraId(){}

    public ZalihaCentraId(Integer centar, String krvnaGrupa) {
        this.centar = centar;
        this.krvnaGrupa = krvnaGrupa;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof ZalihaCentraId that)){
            return false;
        }
        return Objects.equals(centar, that.centar) && Objects.equals(krvnaGrupa, that.krvnaGrupa);
    }

    @Override
    public int hashCode(){
        return Objects.hash(centar,krvnaGrupa);
    }

}