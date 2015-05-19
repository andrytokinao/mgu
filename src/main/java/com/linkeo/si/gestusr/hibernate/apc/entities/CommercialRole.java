package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.entities.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "commercial_role", schema = "", catalog = "siapc")
public class CommercialRole extends GenericEntity implements Serializable {
    private Integer idRole;
    private String nomRole;
    private String description;



    @Id
    @Column(name = "id_role")
    public Integer getIdRole() {
        return idRole;
    }

    public void setIdRole(Integer idRole) {
        this.idRole = idRole;
    }

    @Basic
    @Column(name = "nom_role")
    public String getNomRole() {
        return nomRole;
    }

    public void setNomRole(String nomRole) {
        this.nomRole = nomRole;
    }

    @Basic
    @Column(name = "description")
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CommercialRole that = (CommercialRole) o;

        if (description != null ? !description.equals(that.description) : that.description != null) return false;
        if (idRole != null ? !idRole.equals(that.idRole) : that.idRole != null) return false;
        if (nomRole != null ? !nomRole.equals(that.nomRole) : that.nomRole != null) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = idRole != null ? idRole.hashCode() : 0;
        result = 31 * result + (nomRole != null ? nomRole.hashCode() : 0);
        result = 31 * result + (description != null ? description.hashCode() : 0);
        return result;
    }


    @Override
    @Transient
    public Object getEntityId() {
        return idRole;
    }
}
