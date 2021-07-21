package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "departement", schema = "", catalog = "siapc")
public class Departement extends GenericEntity implements Serializable {
    private Integer idDepartement;
    private Integer idZone;
    private String nomDepartement;
    private String codeDepartement;
    private String langue;
    private Date dateForclusion;

    @Id
    @GeneratedValue
    @Column(name = "id_departement")
    public Integer getIdDepartement() {
        return idDepartement;
    }

    public void setIdDepartement(Integer idDepartement) {
        this.idDepartement = idDepartement;
    }


    @Basic
    @Column(name = "nom_departement")
    public String getNomDepartement() {
        return nomDepartement;
    }

    public void setNomDepartement(String nomDepartement) {
        this.nomDepartement = nomDepartement;
    }

    @Basic
    @Column(name = "code_departement")
    public String getCodeDepartement() {
        return codeDepartement;
    }

    public void setCodeDepartement(String codeDepartement) {
        this.codeDepartement = codeDepartement;
    }

    @Basic
    @Column(name = "langue")
    public String getLangue() {
        return langue;
    }

    public void setLangue(String langue) {
        this.langue = langue;
    }

    @Basic
    @Column(name = "date_forclusion")
    public Date getDateForclusion() {
        return dateForclusion;
    }

    public void setDateForclusion(Date dateForclusion) {
        this.dateForclusion = dateForclusion;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idDepartement;
    }

    @Basic
    @Column(name = "id_zone")
    public Integer getIdZone() {
        return idZone;
    }

    public void setIdZone(Integer idZone) {
        this.idZone = idZone;
    }

    @Override
    public String toString() {
        return "Departement{" +
                "idDepartement=" + idDepartement +
                ", idZone=" + idZone +
                ", nomDepartement='" + nomDepartement + '\'' +
                ", codeDepartement='" + codeDepartement + '\'' +
                ", langue='" + langue + '\'' +
                ", dateForclusion=" + dateForclusion +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Departement that = (Departement) o;
        return getIdDepartement().equals(that.getIdDepartement()) && getIdZone().equals(that.getIdZone()) && getNomDepartement().equals(that.getNomDepartement()) && getCodeDepartement().equals(that.getCodeDepartement()) && Objects.equals(getLangue(), that.getLangue()) && getDateForclusion().equals(that.getDateForclusion());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdDepartement(), getIdZone(), getNomDepartement(), getCodeDepartement(), getLangue(), getDateForclusion());
    }
}
