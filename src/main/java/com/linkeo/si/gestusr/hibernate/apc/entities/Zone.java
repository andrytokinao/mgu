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
public class Zone extends GenericEntity implements Serializable{
    private Integer idZone;

    @Id
    @javax.persistence.Column(name = "id_zone")
    public Integer getIdZone() {
        return idZone;
    }

    public void setIdZone(Integer idZone) {
        this.idZone = idZone;
    }

    private String nomZone;

    @Basic
    @javax.persistence.Column(name = "nom_zone")
    public String getNomZone() {
        return nomZone;
    }

    public void setNomZone(String nomZone) {
        this.nomZone = nomZone;
    }

    private String intituleZoneCommercial;

    @Basic
    @javax.persistence.Column(name = "intitule_zone_commercial")
    public String getIntituleZoneCommercial() {
        return intituleZoneCommercial;
    }

    public void setIntituleZoneCommercial(String intituleZoneCommercial) {
        this.intituleZoneCommercial = intituleZoneCommercial;
    }

    private Byte isPme;

    @Basic
    @javax.persistence.Column(name = "is_pme")
    public Byte getIsPme() {
        return isPme;
    }

    public void setIsPme(Byte isPme) {
        this.isPme = isPme;
    }

    private Byte isTpe;

    @Basic
    @javax.persistence.Column(name = "is_tpe")
    public Byte getIsTpe() {
        return isTpe;
    }

    public void setIsTpe(Byte isTpe) {
        this.isTpe = isTpe;
    }

    private Byte isAgence;

    @Basic
    @javax.persistence.Column(name = "is_agence")
    public Byte getIsAgence() {
        return isAgence;
    }

    public void setIsAgence(Byte isAgence) {
        this.isAgence = isAgence;
    }

    private Byte isIdep;

    @Basic
    @javax.persistence.Column(name = "is_idep")
    public Byte getIsIdep() {
        return isIdep;
    }

    public void setIsIdep(Byte isIdep) {
        this.isIdep = isIdep;
    }

    private Byte isCanada;

    @Basic
    @javax.persistence.Column(name = "is_canada")
    public Byte getIsCanada() {
        return isCanada;
    }

    public void setIsCanada(Byte isCanada) {
        this.isCanada = isCanada;
    }

    private Byte isMarqueBlanche;

    @Basic
    @javax.persistence.Column(name = "is_marque_blanche")
    public Byte getIsMarqueBlanche() {
        return isMarqueBlanche;
    }

    public void setIsMarqueBlanche(Byte isMarqueBlanche) {
        this.isMarqueBlanche = isMarqueBlanche;
    }

    private String destinataireRetoursProspection;

    @Basic
    @javax.persistence.Column(name = "destinataire_retours_prospection")
    public String getDestinataireRetoursProspection() {
        return destinataireRetoursProspection;
    }

    public void setDestinataireRetoursProspection(String destinataireRetoursProspection) {
        this.destinataireRetoursProspection = destinataireRetoursProspection;
    }

    private String organisation;

    @Basic
    @javax.persistence.Column(name = "organisation")
    public String getOrganisation() {
        return organisation;
    }

    public void setOrganisation(String organisation) {
        this.organisation = organisation;
    }

    private String canal;

    @Basic
    @javax.persistence.Column(name = "canal")
    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    private String prefixeCodeBouton;

    @Basic
    @javax.persistence.Column(name = "prefixe_code_bouton")
    public String getPrefixeCodeBouton() {
        return prefixeCodeBouton;
    }

    public void setPrefixeCodeBouton(String prefixeCodeBouton) {
        this.prefixeCodeBouton = prefixeCodeBouton;
    }

    private String prefixeNumeroContrat;

    @Basic
    @javax.persistence.Column(name = "prefixe_numero_contrat")
    public String getPrefixeNumeroContrat() {
        return prefixeNumeroContrat;
    }

    public void setPrefixeNumeroContrat(String prefixeNumeroContrat) {
        this.prefixeNumeroContrat = prefixeNumeroContrat;
    }

    private String donneesTemplates;

    @Basic
    @javax.persistence.Column(name = "donnees_templates")
    public String getDonneesTemplates() {
        return donneesTemplates;
    }

    public void setDonneesTemplates(String donneesTemplates) {
        this.donneesTemplates = donneesTemplates;
    }

    private Integer timezoneOffset;

    @Basic
    @javax.persistence.Column(name = "timezone_offset")
    public Integer getTimezoneOffset() {
        return timezoneOffset;
    }

    public void setTimezoneOffset(Integer timezoneOffset) {
        this.timezoneOffset = timezoneOffset;
    }

    private String codeGed;

    @Basic
    @javax.persistence.Column(name = "code_ged")
    public String getCodeGed() {
        return codeGed;
    }

    public void setCodeGed(String codeGed) {
        this.codeGed = codeGed;
    }



    private List<Commercial> commercials;
    @OneToMany(mappedBy="zone", fetch = FetchType.LAZY)
    public List<Commercial> getCommercials() {
        return commercials;
    }

    public void setCommercials(List<Commercial> commercials) {
        this.commercials = commercials;
    }



    private Integer orgznisationId;


    private Integer pays;

    @Basic
    @Column(name="id_organisation")
    public Integer getOrgznisationId() {
        return orgznisationId;
    }

    public void setOrgznisationId(Integer orgznisationId) {
        this.orgznisationId = orgznisationId;
    }




    @Basic
    @Column(name="id_pays ")
    public Integer getPays() {
        return pays;
    }
    public void setPays(Integer pays) {
        this.pays = pays;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Zone)) return false;

        Zone zone = (Zone) o;

        if (!canal.equals(zone.canal)) return false;
        if (!codeGed.equals(zone.codeGed)) return false;
        if (!commercials.equals(zone.commercials)) return false;
        if (!destinataireRetoursProspection.equals(zone.destinataireRetoursProspection)) return false;
        if (!donneesTemplates.equals(zone.donneesTemplates)) return false;
        if (!idZone.equals(zone.idZone)) return false;
        if (!intituleZoneCommercial.equals(zone.intituleZoneCommercial)) return false;
        if (!isAgence.equals(zone.isAgence)) return false;
        if (!isCanada.equals(zone.isCanada)) return false;
        if (!isIdep.equals(zone.isIdep)) return false;
        if (!isMarqueBlanche.equals(zone.isMarqueBlanche)) return false;
        if (!isPme.equals(zone.isPme)) return false;
        if (!isTpe.equals(zone.isTpe)) return false;
        if (!nomZone.equals(zone.nomZone)) return false;
        if (!organisation.equals(zone.organisation)) return false;
        if (!orgznisationId.equals(zone.orgznisationId)) return false;
        if (!pays.equals(zone.pays)) return false;
        if (!prefixeCodeBouton.equals(zone.prefixeCodeBouton)) return false;
        if (!prefixeNumeroContrat.equals(zone.prefixeNumeroContrat)) return false;
        if (!timezoneOffset.equals(zone.timezoneOffset)) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = idZone.hashCode();
        result = 31 * result + nomZone.hashCode();
        result = 31 * result + intituleZoneCommercial.hashCode();
        result = 31 * result + isPme.hashCode();
        result = 31 * result + isTpe.hashCode();
        result = 31 * result + isAgence.hashCode();
        result = 31 * result + isIdep.hashCode();
        result = 31 * result + isCanada.hashCode();
        result = 31 * result + isMarqueBlanche.hashCode();
        result = 31 * result + destinataireRetoursProspection.hashCode();
        result = 31 * result + organisation.hashCode();
        result = 31 * result + canal.hashCode();
        result = 31 * result + prefixeCodeBouton.hashCode();
        result = 31 * result + prefixeNumeroContrat.hashCode();
        result = 31 * result + donneesTemplates.hashCode();
        result = 31 * result + timezoneOffset.hashCode();
        result = 31 * result + codeGed.hashCode();
        result = 31 * result + commercials.hashCode();
        result = 31 * result + orgznisationId.hashCode();
        result = 31 * result + pays.hashCode();
        return result;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idZone;
    }
}
