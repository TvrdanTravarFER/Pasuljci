package hr.krvnaveza.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "Constants")
public class Konstanta {

    @Id
    @Column(name="ConstKey")
    private String key;

    @Column(name="ConstValue", nullable = false)
    private String val;

    @Column(name="Description", nullable = false)
    private String opis;

    protected Konstanta(){}

    public String getKey() {
        return key;
    }

    public String getVal() {
        return val;
    }

    public String getOpis() {
        return opis;
    }

    public void setVal(String val) {
        this.val = val;
    }

}
