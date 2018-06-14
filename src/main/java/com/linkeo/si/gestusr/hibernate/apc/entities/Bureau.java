package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "bureau", schema = "", catalog = "siapc")
public class Bureau extends GenericEntity implements Serializable{
    private Integer idBureau;
    private String nomBureau;
    private Integer idResponsable;
    private Integer idResponsableAdjoint;
    private Integer zone;

    @Id
    @GeneratedValue
    @Column(name = "id_bureau")
    public Integer getIdBureau() {
        return idBureau;
    }
    public void setIdBureau(final Integer idBureau) {
        this.idBureau = idBureau;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idBureau;
    }

    @Column(name = "nom_bureau")
    public String getNomBureau() {
        return nomBureau;
    }
    public void setNomBureau(final String nomBureau) {
        this.nomBureau = nomBureau;
    }

    @Column(name = "id_responsable")
    public Integer getIdResponsable() {
        return idResponsable;
    }
    public void setIdResponsable(final Integer idResponsable) {
        this.idResponsable = idResponsable;
    }

    @Column(name = "id_responsable_adjoint")
    public Integer getIdResponsableAdjoint() {
        return idResponsableAdjoint;
    }
    public void setIdResponsableAdjoint(final Integer idResponsableAdjoint) {
        this.idResponsableAdjoint = idResponsableAdjoint;
    }

    @Basic
    @Column(name = "id_zone")
    public Integer getZone() {
        return zone;
    }
    public void setZone(Integer zone) {
        this.zone = zone;
    }
}
