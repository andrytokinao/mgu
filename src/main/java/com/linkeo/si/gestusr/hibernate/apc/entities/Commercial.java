package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "commercial", schema = "", catalog = "siapc")
public class Commercial extends GenericEntity implements Serializable {
    private Integer idCommercial;
    private String uidCommercial;
    private String codeComptable;
    private Integer trendOrder;
    private Date dateDepart;
    private Date nouvelleRem;
    private Integer priorite;
    private Integer zone;
    private Integer commercialProfil;
    private Integer commercialRole;
    private Integer cds;

    @Id
    @GeneratedValue
    @Column(name = "id_commercial")
    public Integer getIdCommercial() {
        return idCommercial;
    }

    public void setIdCommercial(Integer idCommercial) {
        this.idCommercial = idCommercial;
    }

    @Basic
    @Column(name = "uid_commercial")
    public String getUidCommercial() {
        return uidCommercial;
    }

    public void setUidCommercial(String uidCommercial) {
        this.uidCommercial = uidCommercial;
    }

    @Basic
    @Column(name = "code_comptable")
    public String getCodeComptable() {
        return codeComptable;
    }

    public void setCodeComptable(String codeComptable) {
        this.codeComptable = codeComptable;
    }


    @Basic
    @Column(name = "trend_order")
    public Integer getTrendOrder() {
        return trendOrder;
    }

    public void setTrendOrder(Integer trendOrder) {
        this.trendOrder = trendOrder;
    }

    @Basic
    @Column(name = "date_depart")
    public Date getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(Date dateDepart) {
        this.dateDepart = dateDepart;
    }

    @Basic
    @Column(name = "nouvelle_rem")
    public Date getNouvelleRem() {
        return nouvelleRem;
    }

    public void setNouvelleRem(Date nouvelleRem) {
        this.nouvelleRem = nouvelleRem;
    }

    @Basic
    @Column(name = "priorite")
    public Integer getPriorite() {
        return priorite;
    }

    public void setPriorite(Integer priorite) {
        this.priorite = priorite;
    }

    @Basic
    @Column(name = "id_profil_commercial")
    public Integer getCommercialProfil() {
        return commercialProfil;
    }

    @Basic
    @Column(name = "id_role_commercial")
    public Integer getCommercialRole() {
        return commercialRole;
    }

    public void setCommercialProfil(Integer commercialProfil) {
        this.commercialProfil = commercialProfil;
    }

    public void setCommercialRole(Integer commercialRole) {
        this.commercialRole = commercialRole;
    }

    public void setCds(Integer cds) {
        this.cds = cds;

    }

    @Basic
    @Column(name = "id_cds")
    public Integer getCds() {
        return cds;
    }

    @Basic
    @Column(name = "id_zone")
    public Integer getZone() {
        return zone;
    }

    public void setZone(Integer zone) {
        this.zone = zone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Commercial)) return false;

        Commercial that = (Commercial) o;

        if (!idCommercial.equals(that.idCommercial)) return false;

        if (!uidCommercial.equals(that.uidCommercial)) return false;

        if ((cds == null && that.cds != null)
                || (cds != null && that.cds == null)) {
            return false;
        } else if (cds != null && that.cds != null && !cds.equals(that.cds)) {
            return false;
        }

        if ((codeComptable == null && that.codeComptable != null)
                || (codeComptable != null && that.codeComptable == null)) {
            return false;
        } else if (codeComptable != null && that.codeComptable != null
                && !codeComptable.equals(that.codeComptable)) {
            return false;
        }

        if ((commercialProfil == null && that.commercialProfil != null)
                || (commercialProfil != null && that.commercialProfil == null)) {
            return false;
        } else if (commercialProfil != null && that.commercialProfil != null
                && !commercialProfil.equals(that.commercialProfil)) {
            return false;
        }

        if ((commercialRole == null && that.commercialRole != null)
                || (commercialRole != null && that.commercialRole == null)) {
            return false;
        } else if (commercialRole != null && that.commercialRole != null
                && !commercialRole.equals(that.commercialRole)) {
            return false;
        }

        if ((dateDepart == null && that.dateDepart != null)
                || (dateDepart != null && that.dateDepart == null)) {
            return false;
        } else if (dateDepart != null && that.dateDepart != null
                && !dateDepart.equals(that.dateDepart)) {
            return false;
        }

        if ((dateDepart == null && that.dateDepart != null)
                || (dateDepart != null && that.dateDepart == null)) {
            return false;
        } else if (dateDepart != null && that.dateDepart != null
                && !dateDepart.equals(that.dateDepart)) {
            return false;
        }

        if ((nouvelleRem == null && that.nouvelleRem != null)
                || (nouvelleRem != null && that.nouvelleRem == null)) {
            return false;
        } else if (nouvelleRem != null && that.nouvelleRem != null
                && !nouvelleRem.equals(that.nouvelleRem)) {
            return false;
        }

        if ((priorite == null && that.priorite != null)
                || (priorite != null && that.priorite == null)) {
            return false;
        } else if (priorite != null && that.priorite != null
                && !priorite.equals(that.priorite)) {
            return false;
        }

        if ((trendOrder == null && that.trendOrder != null)
                || (trendOrder != null && that.trendOrder == null)) {
            return false;
        } else if (trendOrder != null && that.trendOrder != null
                && !trendOrder.equals(that.priorite)) {
            return false;
        }

        if ((zone == null && that.zone != null)
                || (zone != null && that.zone == null)) {
            return false;
        } else if (zone != null && that.zone != null
                && !zone.equals(that.priorite)) {
            return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        int result = idCommercial.hashCode();
        result = 31 * result + uidCommercial.hashCode();
        if (codeComptable != null) {
            result = 31 * result + codeComptable.hashCode();
        }
        if (trendOrder != null) {
            result = 31 * result + trendOrder.hashCode();
        }
        if (dateDepart != null) {
            result = 31 * result + dateDepart.hashCode();
        }
        if (nouvelleRem != null) {
            result = 31 * result + nouvelleRem.hashCode();
        }
        if (priorite != null) {
            result = 31 * result + priorite.hashCode();
        }
        if (zone != null) {
            result = 31 * result + zone.hashCode();
        }
        if (commercialProfil != null) {
            result = 31 * result + commercialProfil.hashCode();
        }
        if (commercialRole != null) {
            result = 31 * result + commercialRole.hashCode();
        }
        if (cds != null) {
            result = 31 * result + cds.hashCode();
        }
        return result;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idCommercial;
    }
}
