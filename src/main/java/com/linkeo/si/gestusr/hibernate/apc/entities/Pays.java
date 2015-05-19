package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.entities.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "pays", schema = "", catalog = "siapc")
public class Pays  extends GenericEntity implements Serializable {
    private Integer idPays;
    private String codeAlpha2;
    private String codeAlpha3;
    private String businessRegistrationIdentifier;
    private String langueOfficielle;
    private String config;

    @Id
    @Column(name = "id_pays")
    public Integer getIdPays() {
        return idPays;
    }

    public void setIdPays(Integer idPays) {
        this.idPays = idPays;
    }

    @Basic
    @Column(name = "code_alpha2")
    public String getCodeAlpha2() {
        return codeAlpha2;
    }

    public void setCodeAlpha2(String codeAlpha2) {
        this.codeAlpha2 = codeAlpha2;
    }

    @Basic
    @Column(name = "code_alpha3")
    public String getCodeAlpha3() {
        return codeAlpha3;
    }

    public void setCodeAlpha3(String codeAlpha3) {
        this.codeAlpha3 = codeAlpha3;
    }

    @Basic
    @Column(name = "business_registration_identifier")
    public String getBusinessRegistrationIdentifier() {
        return businessRegistrationIdentifier;
    }

    public void setBusinessRegistrationIdentifier(String businessRegistrationIdentifier) {
        this.businessRegistrationIdentifier = businessRegistrationIdentifier;
    }

    @Basic
    @Column(name = "langue_officielle")
    public String getLangueOfficielle() {
        return langueOfficielle;
    }

    public void setLangueOfficielle(String langueOfficielle) {
        this.langueOfficielle = langueOfficielle;
    }

    @Basic
    @Column(name = "config")
    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Pays that = (Pays) o;

        if (businessRegistrationIdentifier != null ? !businessRegistrationIdentifier.equals(that.businessRegistrationIdentifier) : that.businessRegistrationIdentifier != null)
            return false;
        if (codeAlpha2 != null ? !codeAlpha2.equals(that.codeAlpha2) : that.codeAlpha2 != null) return false;
        if (codeAlpha3 != null ? !codeAlpha3.equals(that.codeAlpha3) : that.codeAlpha3 != null) return false;
        if (config != null ? !config.equals(that.config) : that.config != null) return false;
        if (idPays != null ? !idPays.equals(that.idPays) : that.idPays != null) return false;
        if (langueOfficielle != null ? !langueOfficielle.equals(that.langueOfficielle) : that.langueOfficielle != null)
            return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = idPays != null ? idPays.hashCode() : 0;
        result = 31 * result + (codeAlpha2 != null ? codeAlpha2.hashCode() : 0);
        result = 31 * result + (codeAlpha3 != null ? codeAlpha3.hashCode() : 0);
        result = 31 * result + (businessRegistrationIdentifier != null ? businessRegistrationIdentifier.hashCode() : 0);
        result = 31 * result + (langueOfficielle != null ? langueOfficielle.hashCode() : 0);
        result = 31 * result + (config != null ? config.hashCode() : 0);
        return result;
    }


    @Override
    @Transient
    public Object getEntityId() {
        return idPays;
    }
}
