package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * Created by tvillard on 05/11/2015.
 */
@Entity
@Table(name = "crm_mapping_dpt_zone", schema = "", catalog = "siapc")
public class CrmMappingDptZone extends GenericEntity implements Serializable {

    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;

    @Column(name = "id_departement")
    private Integer idDepartement;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_zone")
    private Zone zone;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_bureau")
    private Bureau bureau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_commercial")
    private Commercial commercial;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_technico_commercial")
    private Commercial technico;

    @Column(name = "code_departement")
    private String codeDepartement;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdDepartement() {
        return idDepartement;
    }

    public void setIdDepartement(Integer idDepartement) {
        this.idDepartement = idDepartement;
    }


    public String getCodeDepartement() {
        return codeDepartement;
    }

    public void setCodeDepartement(String codeDepartement) {
        this.codeDepartement = codeDepartement;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public Bureau getBureau() {
        return bureau;
    }

    public void setBureau(Bureau bureau) {
        this.bureau = bureau;
    }

    public Commercial getCommercial() {
        return commercial;
    }

    public void setCommercial(Commercial commercial) {
        this.commercial = commercial;
    }

    public Commercial getTechnico() {
        return technico;
    }

    public void setTechnico(Commercial technico) {
        this.technico = technico;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CrmMappingDptZone that = (CrmMappingDptZone) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CrmMappingDptZone#" + id + " {" +
                "idDepartement=" + idDepartement +
                ", codeDepartement='" + codeDepartement + "'" +
                ", zone=" + zone +
                ", bureau=" + bureau +
                ", commercial=" + (commercial != null ? commercial.getUidCommercial() : null) +
                ", technico=" + (technico != null ? technico.getUidCommercial() : null) +
                '}';
    }
}
