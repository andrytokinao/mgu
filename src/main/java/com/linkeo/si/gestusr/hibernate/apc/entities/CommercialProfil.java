package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.entities.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "commercial_profil", schema = "", catalog = "siapc")
public class CommercialProfil  extends GenericEntity implements Serializable {
    private Integer idProfil;
    private String nomProfil;



    @Id
    @Column(name = "id_profil")
    public Integer getIdProfil() {
        return idProfil;
    }

    public void setIdProfil(Integer idProfil) {
        this.idProfil = idProfil;
    }

    @Basic
    @Column(name = "nom_profil")
    public String getNomProfil() {
        return nomProfil;
    }

    public void setNomProfil(String nomProfil) {
        this.nomProfil = nomProfil;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CommercialProfil that = (CommercialProfil) o;

        if (idProfil != null ? !idProfil.equals(that.idProfil) : that.idProfil != null) return false;
        if (nomProfil != null ? !nomProfil.equals(that.nomProfil) : that.nomProfil != null) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = idProfil != null ? idProfil.hashCode() : 0;
        result = 31 * result + (nomProfil != null ? nomProfil.hashCode() : 0);
        return result;
    }


    @Override
    @Transient
    public Object getEntityId() {
        return idProfil;
    }
}
