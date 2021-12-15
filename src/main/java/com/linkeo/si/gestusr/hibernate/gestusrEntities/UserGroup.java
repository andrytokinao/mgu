package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;
import javax.persistence.*;

@Entity
@Table(name = "user_group")
public class UserGroup extends GenericEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_user_groupe")
    @NonVisual
    private Integer idUserGroupe;

    @Basic
    @Column(name = "nom")
    private String nom;

    @Basic
    @Column(name = "pays")
    private String pays;

    @Basic
    @Column(name = "organisation_ids")
    private String organisationIds;

    @Basic
    @Column(name = "actif")
    private Integer actif;

    @Override
    public Object getEntityId() {
        return idUserGroupe;
    }

    public Integer getIduserGroupe() {
        return idUserGroupe;
    }

    public void setIduserGroupe(Integer iduserGroupe) {
        this.idUserGroupe = iduserGroupe;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getOrganisationIds() {
        return organisationIds;
    }

    public void setOrganisationIds(String organisationIds) {
        this.organisationIds = organisationIds;
    }

    public Integer getActif() {
        return actif;
    }

    public void setActif(Integer actif) {
        this.actif = actif;
    }
}
