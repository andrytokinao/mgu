package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;


import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;


/**
 * Created by wfarhat on 22/05/2015.
 */


@Entity
@Table(name = "crm_utilisateur", schema = "", catalog = "siapc")
public class CrmUtilisateur extends GenericEntity implements Serializable {
    private Integer idUtilisateur;

    @Id
    @GeneratedValue
    @Column(name = "id_utilisateur")
    public Integer getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Integer idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    private String uidUtilisateur;

    @Basic
    @Column(name = "uid_utilisateur")
    public String getUidUtilisateur() {
        return uidUtilisateur;
    }

    public void setUidUtilisateur(String uidUtilisateur) {
        this.uidUtilisateur = uidUtilisateur;
    }

    private String pseudoUtilisateur;

    @Basic
    @Column(name = "pseudo_utilisateur")
    public String getPseudoUtilisateur() {
        return pseudoUtilisateur;
    }

    public void setPseudoUtilisateur(String pseudoUtilisateur) {
        this.pseudoUtilisateur = pseudoUtilisateur;
    }

    private String numeroExtension;

    @Basic
    @Column(name = "numero_extension")
    public String getNumeroExtension() {
        return numeroExtension;
    }

    public void setNumeroExtension(String numeroExtension) {
        this.numeroExtension = numeroExtension;
    }

    private String typeUtilisateur;

    @Basic
    @Column(name = "type_utilisateur")
    public String getTypeUtilisateur() {
        return typeUtilisateur;
    }

    public void setTypeUtilisateur(String typeUtilisateur) {
        this.typeUtilisateur = typeUtilisateur;
    }

    private Integer idZone;

    @Basic
    @Column(name = "id_zone")
    public Integer getIdZone() {
        return idZone;
    }

    public void setIdZone(Integer idZone) {
        this.idZone = idZone;
    }

    private String mobile;

    @Basic
    @Column(name = "mobile")
    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    private String codePostal;

    @Basic
    @Column(name = "code_postal")
    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    private String adresse;

    @Basic
    @Column(name = "adresse")
    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    private String ville;

    @Basic
    @Column(name = "ville")
    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    private String email;

    @Basic
    @Column(name = "email")
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    private Byte actif;

    @Basic
    @Column(name = "actif")
    public Byte getActif() {
        return actif;
    }

    public void setActif(Byte actif) {
        this.actif = actif;
    }

    private String pays;

    @Basic
    @Column(name = "pays")
    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    private String firstName;

    @Basic
    @Column(name = "first_name")
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    private String lastName;

    @Basic
    @Column(name = "last_name")
    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    private BigDecimal latitude;

    @Basic
    @Column(name = "latitude")
    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    private BigDecimal longitude;

    @Basic
    @Column(name = "longitude")
    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    private String roles;

    @Basic
    @Column(name = "roles")
    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CrmUtilisateur that = (CrmUtilisateur) o;

        if (actif != null ? !actif.equals(that.actif) : that.actif != null) return false;
        if (adresse != null ? !adresse.equals(that.adresse) : that.adresse != null) return false;
        if (codePostal != null ? !codePostal.equals(that.codePostal) : that.codePostal != null) return false;
        if (email != null ? !email.equals(that.email) : that.email != null) return false;
        if (firstName != null ? !firstName.equals(that.firstName) : that.firstName != null) return false;
        if (idUtilisateur != null ? !idUtilisateur.equals(that.idUtilisateur) : that.idUtilisateur != null)
            return false;
        if (idZone != null ? !idZone.equals(that.idZone) : that.idZone != null) return false;
        if (lastName != null ? !lastName.equals(that.lastName) : that.lastName != null) return false;
        if (latitude != null ? !latitude.equals(that.latitude) : that.latitude != null) return false;
        if (longitude != null ? !longitude.equals(that.longitude) : that.longitude != null) return false;
        if (mobile != null ? !mobile.equals(that.mobile) : that.mobile != null) return false;
        if (numeroExtension != null ? !numeroExtension.equals(that.numeroExtension) : that.numeroExtension != null)
            return false;
        if (pays != null ? !pays.equals(that.pays) : that.pays != null) return false;
        if (pseudoUtilisateur != null ? !pseudoUtilisateur.equals(that.pseudoUtilisateur) : that.pseudoUtilisateur != null)
            return false;
        if (roles != null ? !roles.equals(that.roles) : that.roles != null) return false;
        if (typeUtilisateur != null ? !typeUtilisateur.equals(that.typeUtilisateur) : that.typeUtilisateur != null)
            return false;
        if (uidUtilisateur != null ? !uidUtilisateur.equals(that.uidUtilisateur) : that.uidUtilisateur != null)
            return false;
        if (ville != null ? !ville.equals(that.ville) : that.ville != null) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = idUtilisateur != null ? idUtilisateur.hashCode() : 0;
        result = 31 * result + (uidUtilisateur != null ? uidUtilisateur.hashCode() : 0);
        result = 31 * result + (pseudoUtilisateur != null ? pseudoUtilisateur.hashCode() : 0);
        result = 31 * result + (numeroExtension != null ? numeroExtension.hashCode() : 0);
        result = 31 * result + (typeUtilisateur != null ? typeUtilisateur.hashCode() : 0);
        result = 31 * result + (idZone != null ? idZone.hashCode() : 0);
        result = 31 * result + (mobile != null ? mobile.hashCode() : 0);
        result = 31 * result + (codePostal != null ? codePostal.hashCode() : 0);
        result = 31 * result + (adresse != null ? adresse.hashCode() : 0);
        result = 31 * result + (ville != null ? ville.hashCode() : 0);
        result = 31 * result + (email != null ? email.hashCode() : 0);
        result = 31 * result + (actif != null ? actif.hashCode() : 0);
        result = 31 * result + (pays != null ? pays.hashCode() : 0);
        result = 31 * result + (firstName != null ? firstName.hashCode() : 0);
        result = 31 * result + (lastName != null ? lastName.hashCode() : 0);
        result = 31 * result + (latitude != null ? latitude.hashCode() : 0);
        result = 31 * result + (longitude != null ? longitude.hashCode() : 0);
        result = 31 * result + (roles != null ? roles.hashCode() : 0);
        return result;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idUtilisateur;
    }

}
