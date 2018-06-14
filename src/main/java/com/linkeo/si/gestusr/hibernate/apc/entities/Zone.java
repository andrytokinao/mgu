package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@javax.persistence.Table(name = "zone", schema = "", catalog = "siapc")
public class Zone extends GenericEntity implements Serializable {
    private Integer idZone;
    private String nomZone;
    private String intituleZoneCommercial;
    private Byte isPme;
    private Byte isTpe;
    private Byte isAgence;
    private Byte isIdep;
    private Byte isCanada;
    private Byte isMarqueBlanche;
    private String destinataireRetoursProspection;
    private String organisation;
    private String canal;
    private String prefixeCodeBouton;
    private String prefixeNumeroContrat;
    private String donneesTemplates;
    private Integer timezoneOffset;
    private String codeGed;
    private Integer idResponsable;
    private List<Commercial> commercials;
    private Integer orgznisationId;
    private Integer pays;

    @Id
    @GeneratedValue
    @javax.persistence.Column(name = "id_zone")
    public Integer getIdZone() {
        return idZone;
    }

    public void setIdZone(Integer idZone) {
        this.idZone = idZone;
    }

    @Basic
    @javax.persistence.Column(name = "nom_zone")
    public String getNomZone() {
        return nomZone;
    }

    public void setNomZone(String nomZone) {
        this.nomZone = nomZone;
    }

    @Basic
    @javax.persistence.Column(name = "intitule_zone_commercial")
    public String getIntituleZoneCommercial() {
        return intituleZoneCommercial;
    }

    public void setIntituleZoneCommercial(String intituleZoneCommercial) {
        this.intituleZoneCommercial = intituleZoneCommercial;
    }

    @Basic
    @javax.persistence.Column(name = "is_pme")
    public Byte getIsPme() {
        return isPme;
    }

    public void setIsPme(Byte isPme) {
        this.isPme = isPme;
    }

    @Basic
    @javax.persistence.Column(name = "is_tpe")
    public Byte getIsTpe() {
        return isTpe;
    }

    public void setIsTpe(Byte isTpe) {
        this.isTpe = isTpe;
    }

    @Basic
    @javax.persistence.Column(name = "is_agence")
    public Byte getIsAgence() {
        return isAgence;
    }

    public void setIsAgence(Byte isAgence) {
        this.isAgence = isAgence;
    }

    @Basic
    @javax.persistence.Column(name = "is_idep")
    public Byte getIsIdep() {
        return isIdep;
    }

    public void setIsIdep(Byte isIdep) {
        this.isIdep = isIdep;
    }

    @Basic
    @javax.persistence.Column(name = "is_canada")
    public Byte getIsCanada() {
        return isCanada;
    }

    public void setIsCanada(Byte isCanada) {
        this.isCanada = isCanada;
    }

    @Basic
    @javax.persistence.Column(name = "is_marque_blanche")
    public Byte getIsMarqueBlanche() {
        return isMarqueBlanche;
    }

    public void setIsMarqueBlanche(Byte isMarqueBlanche) {
        this.isMarqueBlanche = isMarqueBlanche;
    }

    @Basic
    @javax.persistence.Column(name = "destinataire_retours_prospection")
    public String getDestinataireRetoursProspection() {
        return destinataireRetoursProspection;
    }

    public void setDestinataireRetoursProspection(String destinataireRetoursProspection) {
        this.destinataireRetoursProspection = destinataireRetoursProspection;
    }

    @Basic
    @javax.persistence.Column(name = "organisation")
    public String getOrganisation() {
        return organisation;
    }

    public void setOrganisation(String organisation) {
        this.organisation = organisation;
    }

    @Basic
    @javax.persistence.Column(name = "canal")
    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    @Basic
    @javax.persistence.Column(name = "prefixe_code_bouton")
    public String getPrefixeCodeBouton() {
        return prefixeCodeBouton;
    }

    public void setPrefixeCodeBouton(String prefixeCodeBouton) {
        this.prefixeCodeBouton = prefixeCodeBouton;
    }

    @Basic
    @javax.persistence.Column(name = "prefixe_numero_contrat")
    public String getPrefixeNumeroContrat() {
        return prefixeNumeroContrat;
    }

    public void setPrefixeNumeroContrat(String prefixeNumeroContrat) {
        this.prefixeNumeroContrat = prefixeNumeroContrat;
    }

    @Basic
    @javax.persistence.Column(name = "donnees_templates")
    public String getDonneesTemplates() {
        return donneesTemplates;
    }

    public void setDonneesTemplates(String donneesTemplates) {
        this.donneesTemplates = donneesTemplates;
    }

    @Basic
    @javax.persistence.Column(name = "timezone_offset")
    public Integer getTimezoneOffset() {
        return timezoneOffset;
    }

    public void setTimezoneOffset(Integer timezoneOffset) {
        this.timezoneOffset = timezoneOffset;
    }

    @Basic
    @javax.persistence.Column(name = "code_ged")
    public String getCodeGed() {
        return codeGed;
    }

    public void setCodeGed(String codeGed) {
        this.codeGed = codeGed;
    }

    @Column(name = "id_responsable")
    public Integer getIdResponsable() {
        return idResponsable;
    }

    public void setIdResponsable(final Integer idResponsable) {
        this.idResponsable = idResponsable;
    }

    @OneToMany(mappedBy = "zone", fetch = FetchType.LAZY)
    public List<Commercial> getCommercials() {
        return commercials;
    }

    public void setCommercials(List<Commercial> commercials) {
        this.commercials = commercials;
    }

    @Basic
    @Column(name = "id_organisation")
    public Integer getOrgznisationId() {
        return orgznisationId;
    }

    public void setOrgznisationId(Integer orgznisationId) {
        this.orgznisationId = orgznisationId;
    }


    @Basic
    @Column(name = "id_pays ")
    public Integer getPays() {
        return pays;
    }

    public void setPays(Integer pays) {
        this.pays = pays;
    }


    @Override
    @Transient
    public Object getEntityId() {
        return idZone;
    }
}
