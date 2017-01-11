package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import javax.persistence.criteria.CriteriaBuilder;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "commercial", schema = "", catalog = "siapc")
public class Commercial extends GenericEntity implements Serializable {
    private Integer idCommercial;
    private String uidCommercial;
	private Date dateArrivee;
	private Date dateDepart;
    private Date nouvelleRem;
    private Integer priorite;
    private Integer zone;
	private Integer zonePrecedente;
	private Integer commercialProfil;
    private Integer commercialRole;
	private Integer rolePrecedent;
    private Integer cds;
	private Integer cdz;
	private Integer cdsPrecedent;
	private Date dateChangementCds;
	private Date dateChangementRole;
	private Date dateChangementZone;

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
	@Column(name = "date_arrivee")
	public Date getDateArrivee() {
		return dateArrivee;
	}

	public void setDateArrivee(Date dateArrivee) {
		this.dateArrivee = dateArrivee;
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

	public void setCommercialProfil(Integer commercialProfil) {
		this.commercialProfil = commercialProfil;
	}

    @Basic
    @Column(name = "id_role_commercial")
    public Integer getCommercialRole() {
        return commercialRole;
    }

    public void setCommercialRole(Integer commercialRole) {
        this.commercialRole = commercialRole;
    }

	@Basic
	@Column(name = "id_role_precedent")
	public Integer getRolePrecedent() {
		return rolePrecedent;
	}
	public void setRolePrecedent(Integer role) {
		this.rolePrecedent = role;
	}

	@Basic
	@Column(name = "date_changement_role")
	public Date getDateChangementRole() {
		return dateChangementRole;
	}
	public void setDateChangementRole(Date dateChangementRole) {
		this.dateChangementRole = dateChangementRole;
	}

	@Basic
    @Column(name = "id_cds")
    public Integer getCds() {
        return cds;
    }
	public void setCds(Integer cds) {
		this.cds = cds;
	}

	@Basic
	@Column(name = "id_cdz")
	public Integer getCdz() {
		return cdz;
	}
	public void setCdz(Integer cdz) {
		this.cdz = cdz;
	}

	@Basic
	@Column(name = "id_cds_precedent")
	public Integer getCdsPrecedent() {
		return cdsPrecedent;
	}
	public void setCdsPrecedent(Integer cdsPrecedent) {
		this.cdsPrecedent = cdsPrecedent;
	}

	@Basic
	@Column(name = "date_changement_cds")
	public Date getDateChangementCds() {
		return dateChangementCds;
	}
	public void setDateChangementCds(Date dateChangementCds) {
		this.dateChangementCds = dateChangementCds;
	}

	@Basic
    @Column(name = "id_zone")
    public Integer getZone() {
        return zone;
    }
    public void setZone(Integer zone) {
        this.zone = zone;
    }


	@Basic
	@Column(name = "id_zone_precedente")
	public Integer getZonePrecedente() {
		return zonePrecedente;
	}
	public void setZonePrecedente(Integer zonePrecedente) {
		this.zonePrecedente = zonePrecedente;
	}

	@Basic
	@Column(name = "date_changement_zone")
	public Date getDateChangementZone() {
		return dateChangementZone;
	}
	public void setDateChangementZone(Date dateChangementZone) {
		this.dateChangementZone = dateChangementZone;
	}
	
	
	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Commercial that = (Commercial) o;
		return Objects.equals(idCommercial, that.idCommercial) &&
				Objects.equals(uidCommercial, that.uidCommercial) &&
				Objects.equals(dateArrivee, that.dateArrivee) &&
				Objects.equals(dateDepart, that.dateDepart) &&
				Objects.equals(nouvelleRem, that.nouvelleRem) &&
				Objects.equals(priorite, that.priorite) &&
				Objects.equals(zone, that.zone) &&
				Objects.equals(zonePrecedente, that.zonePrecedente) &&
				Objects.equals(commercialProfil, that.commercialProfil) &&
				Objects.equals(commercialRole, that.commercialRole) &&
				Objects.equals(rolePrecedent, that.rolePrecedent) &&
				Objects.equals(cds, that.cds) &&
				Objects.equals(cdz, that.cdz) &&
				Objects.equals(cdsPrecedent, that.cdsPrecedent);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idCommercial, uidCommercial, dateArrivee, dateDepart, nouvelleRem, priorite, zone, zonePrecedente, commercialProfil, commercialRole, rolePrecedent, cds, cdsPrecedent);
	}

	@Override
    @Transient
    public Object getEntityId() {
        return idCommercial;
    }
}
