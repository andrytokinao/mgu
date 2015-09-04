package com.linkeo.si.gestusr.hibernate.apc.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;

import java.io.Serializable;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Entity
@Table(name = "organisation", schema = "", catalog = "siapc")
public class Organisation extends GenericEntity  implements Serializable {
    private Integer idOrganisation;
    private String nomOrganisation;
    private String canal;
    private Byte ecritureComptable;
    private String extensionNdd;
    private Byte produireFacture;
    private Byte blocageAgenda;
    private Byte envoiEmail;
    private Byte envoiFax;
    private Byte envoiSms;
    private Byte envoiEmailValidationRdv;
    private Byte envoiFaxValidationRdv;
    private Byte envoiSmsValidationRdv;
    private Byte envoiEmailConfirmationRdv;
    private Byte envoiFaxConfirmationRdv;
    private Byte envoiSmsConfirmationRdv;
    private Byte envoiSmsAnnulationRdv;
    private Byte filtrerDateParutionAnnuaire;
    private Integer creationRdvParConseillerJusquauSemaine;
    private String parametrage;
    private Byte envoiEmailResiliation;
    private Byte envoiLettreConfirmationResiliation;
    private Integer propositionCreneauSemaineDebut;
    private Integer propositionCreneauSemaineFin;
    private Byte synchroPropositionCreneaux;

    @Id
    @GeneratedValue
    @Column(name = "id_organisation", nullable = false, insertable = true, updatable = true)
    public Integer getIdOrganisation() {
        return idOrganisation;
    }

    public void setIdOrganisation(Integer idOrganisation) {
        this.idOrganisation = idOrganisation;
    }

    @Basic
    @Column(name = "nom_organisation", nullable = true, insertable = true, updatable = true, length = 50)
    public String getNomOrganisation() {
        return nomOrganisation;
    }

    public void setNomOrganisation(String nomOrganisation) {
        this.nomOrganisation = nomOrganisation;
    }

    @Basic
    @Column(name = "canal", nullable = true, insertable = true, updatable = true, length = 2)
    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    @Basic
    @Column(name = "ecriture_comptable", nullable = true, insertable = true, updatable = true)
    public Byte getEcritureComptable() {
        return ecritureComptable;
    }

    public void setEcritureComptable(Byte ecritureComptable) {
        this.ecritureComptable = ecritureComptable;
    }

    @Basic
    @Column(name = "extension_ndd", nullable = true, insertable = true, updatable = true, length = 20)
    public String getExtensionNdd() {
        return extensionNdd;
    }

    public void setExtensionNdd(String extensionNdd) {
        this.extensionNdd = extensionNdd;
    }

    @Basic
    @Column(name = "produire_facture", nullable = true, insertable = true, updatable = true)
    public Byte getProduireFacture() {
        return produireFacture;
    }

    public void setProduireFacture(Byte produireFacture) {
        this.produireFacture = produireFacture;
    }

    @Basic
    @Column(name = "blocage_agenda", nullable = true, insertable = true, updatable = true)
    public Byte getBlocageAgenda() {
        return blocageAgenda;
    }

    public void setBlocageAgenda(Byte blocageAgenda) {
        this.blocageAgenda = blocageAgenda;
    }

    @Basic
    @Column(name = "envoi_email", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiEmail() {
        return envoiEmail;
    }

    public void setEnvoiEmail(Byte envoiEmail) {
        this.envoiEmail = envoiEmail;
    }

    @Basic
    @Column(name = "envoi_fax", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiFax() {
        return envoiFax;
    }

    public void setEnvoiFax(Byte envoiFax) {
        this.envoiFax = envoiFax;
    }

    @Basic
    @Column(name = "envoi_sms", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiSms() {
        return envoiSms;
    }

    public void setEnvoiSms(Byte envoiSms) {
        this.envoiSms = envoiSms;
    }

    @Basic
    @Column(name = "envoi_email_validation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiEmailValidationRdv() {
        return envoiEmailValidationRdv;
    }

    public void setEnvoiEmailValidationRdv(Byte envoiEmailValidationRdv) {
        this.envoiEmailValidationRdv = envoiEmailValidationRdv;
    }

    @Basic
    @Column(name = "envoi_fax_validation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiFaxValidationRdv() {
        return envoiFaxValidationRdv;
    }

    public void setEnvoiFaxValidationRdv(Byte envoiFaxValidationRdv) {
        this.envoiFaxValidationRdv = envoiFaxValidationRdv;
    }

    @Basic
    @Column(name = "envoi_sms_validation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiSmsValidationRdv() {
        return envoiSmsValidationRdv;
    }

    public void setEnvoiSmsValidationRdv(Byte envoiSmsValidationRdv) {
        this.envoiSmsValidationRdv = envoiSmsValidationRdv;
    }

    @Basic
    @Column(name = "envoi_email_confirmation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiEmailConfirmationRdv() {
        return envoiEmailConfirmationRdv;
    }

    public void setEnvoiEmailConfirmationRdv(Byte envoiEmailConfirmationRdv) {
        this.envoiEmailConfirmationRdv = envoiEmailConfirmationRdv;
    }

    @Basic
    @Column(name = "envoi_fax_confirmation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiFaxConfirmationRdv() {
        return envoiFaxConfirmationRdv;
    }

    public void setEnvoiFaxConfirmationRdv(Byte envoiFaxConfirmationRdv) {
        this.envoiFaxConfirmationRdv = envoiFaxConfirmationRdv;
    }

    @Basic
    @Column(name = "envoi_sms_confirmation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiSmsConfirmationRdv() {
        return envoiSmsConfirmationRdv;
    }

    public void setEnvoiSmsConfirmationRdv(Byte envoiSmsConfirmationRdv) {
        this.envoiSmsConfirmationRdv = envoiSmsConfirmationRdv;
    }

    @Basic
    @Column(name = "envoi_sms_annulation_rdv", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiSmsAnnulationRdv() {
        return envoiSmsAnnulationRdv;
    }

    public void setEnvoiSmsAnnulationRdv(Byte envoiSmsAnnulationRdv) {
        this.envoiSmsAnnulationRdv = envoiSmsAnnulationRdv;
    }

    @Basic
    @Column(name = "filtrer_date_parution_annuaire", nullable = true, insertable = true, updatable = true)
    public Byte getFiltrerDateParutionAnnuaire() {
        return filtrerDateParutionAnnuaire;
    }

    public void setFiltrerDateParutionAnnuaire(Byte filtrerDateParutionAnnuaire) {
        this.filtrerDateParutionAnnuaire = filtrerDateParutionAnnuaire;
    }

    @Basic
    @Column(name = "creation_rdv_par_conseiller_jusquau_semaine", nullable = true, insertable = true, updatable = true)
    public Integer getCreationRdvParConseillerJusquauSemaine() {
        return creationRdvParConseillerJusquauSemaine;
    }

    public void setCreationRdvParConseillerJusquauSemaine(Integer creationRdvParConseillerJusquauSemaine) {
        this.creationRdvParConseillerJusquauSemaine = creationRdvParConseillerJusquauSemaine;
    }

    @Basic
    @Column(name = "parametrage", nullable = true, insertable = true, updatable = true, length = 65535)
    public String getParametrage() {
        return parametrage;
    }

    public void setParametrage(String parametrage) {
        this.parametrage = parametrage;
    }

    @Basic
    @Column(name = "envoi_email_resiliation", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiEmailResiliation() {
        return envoiEmailResiliation;
    }

    public void setEnvoiEmailResiliation(Byte envoiEmailResiliation) {
        this.envoiEmailResiliation = envoiEmailResiliation;
    }

    @Basic
    @Column(name = "envoi_lettre_confirmation_resiliation", nullable = true, insertable = true, updatable = true)
    public Byte getEnvoiLettreConfirmationResiliation() {
        return envoiLettreConfirmationResiliation;
    }

    public void setEnvoiLettreConfirmationResiliation(Byte envoiLettreConfirmationResiliation) {
        this.envoiLettreConfirmationResiliation = envoiLettreConfirmationResiliation;
    }

    @Basic
    @Column(name = "proposition_creneau_semaine_debut", nullable = true, insertable = true, updatable = true)
    public Integer getPropositionCreneauSemaineDebut() {
        return propositionCreneauSemaineDebut;
    }

    public void setPropositionCreneauSemaineDebut(Integer propositionCreneauSemaineDebut) {
        this.propositionCreneauSemaineDebut = propositionCreneauSemaineDebut;
    }

    @Basic
    @Column(name = "proposition_creneau_semaine_fin", nullable = true, insertable = true, updatable = true)
    public Integer getPropositionCreneauSemaineFin() {
        return propositionCreneauSemaineFin;
    }

    public void setPropositionCreneauSemaineFin(Integer propositionCreneauSemaineFin) {
        this.propositionCreneauSemaineFin = propositionCreneauSemaineFin;
    }

    @Basic
    @Column(name = "synchro_proposition_creneaux", nullable = true, insertable = true, updatable = true)
    public Byte getSynchroPropositionCreneaux() {
        return synchroPropositionCreneaux;
    }

    public void setSynchroPropositionCreneaux(Byte synchroPropositionCreneaux) {
        this.synchroPropositionCreneaux = synchroPropositionCreneaux;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Organisation that = (Organisation) o;

        if (blocageAgenda != null ? !blocageAgenda.equals(that.blocageAgenda) : that.blocageAgenda != null)
            return false;
        if (canal != null ? !canal.equals(that.canal) : that.canal != null) return false;
        if (creationRdvParConseillerJusquauSemaine != null ? !creationRdvParConseillerJusquauSemaine.equals(that.creationRdvParConseillerJusquauSemaine) : that.creationRdvParConseillerJusquauSemaine != null)
            return false;
        if (ecritureComptable != null ? !ecritureComptable.equals(that.ecritureComptable) : that.ecritureComptable != null)
            return false;
        if (envoiEmail != null ? !envoiEmail.equals(that.envoiEmail) : that.envoiEmail != null) return false;
        if (envoiEmailConfirmationRdv != null ? !envoiEmailConfirmationRdv.equals(that.envoiEmailConfirmationRdv) : that.envoiEmailConfirmationRdv != null)
            return false;
        if (envoiEmailResiliation != null ? !envoiEmailResiliation.equals(that.envoiEmailResiliation) : that.envoiEmailResiliation != null)
            return false;
        if (envoiEmailValidationRdv != null ? !envoiEmailValidationRdv.equals(that.envoiEmailValidationRdv) : that.envoiEmailValidationRdv != null)
            return false;
        if (envoiFax != null ? !envoiFax.equals(that.envoiFax) : that.envoiFax != null) return false;
        if (envoiFaxConfirmationRdv != null ? !envoiFaxConfirmationRdv.equals(that.envoiFaxConfirmationRdv) : that.envoiFaxConfirmationRdv != null)
            return false;
        if (envoiFaxValidationRdv != null ? !envoiFaxValidationRdv.equals(that.envoiFaxValidationRdv) : that.envoiFaxValidationRdv != null)
            return false;
        if (envoiLettreConfirmationResiliation != null ? !envoiLettreConfirmationResiliation.equals(that.envoiLettreConfirmationResiliation) : that.envoiLettreConfirmationResiliation != null)
            return false;
        if (envoiSms != null ? !envoiSms.equals(that.envoiSms) : that.envoiSms != null) return false;
        if (envoiSmsAnnulationRdv != null ? !envoiSmsAnnulationRdv.equals(that.envoiSmsAnnulationRdv) : that.envoiSmsAnnulationRdv != null)
            return false;
        if (envoiSmsConfirmationRdv != null ? !envoiSmsConfirmationRdv.equals(that.envoiSmsConfirmationRdv) : that.envoiSmsConfirmationRdv != null)
            return false;
        if (envoiSmsValidationRdv != null ? !envoiSmsValidationRdv.equals(that.envoiSmsValidationRdv) : that.envoiSmsValidationRdv != null)
            return false;
        if (extensionNdd != null ? !extensionNdd.equals(that.extensionNdd) : that.extensionNdd != null) return false;
        if (filtrerDateParutionAnnuaire != null ? !filtrerDateParutionAnnuaire.equals(that.filtrerDateParutionAnnuaire) : that.filtrerDateParutionAnnuaire != null)
            return false;
        if (idOrganisation != null ? !idOrganisation.equals(that.idOrganisation) : that.idOrganisation != null)
            return false;
        if (nomOrganisation != null ? !nomOrganisation.equals(that.nomOrganisation) : that.nomOrganisation != null)
            return false;
        if (parametrage != null ? !parametrage.equals(that.parametrage) : that.parametrage != null) return false;
        if (produireFacture != null ? !produireFacture.equals(that.produireFacture) : that.produireFacture != null)
            return false;
        if (propositionCreneauSemaineDebut != null ? !propositionCreneauSemaineDebut.equals(that.propositionCreneauSemaineDebut) : that.propositionCreneauSemaineDebut != null)
            return false;
        if (propositionCreneauSemaineFin != null ? !propositionCreneauSemaineFin.equals(that.propositionCreneauSemaineFin) : that.propositionCreneauSemaineFin != null)
            return false;
        if (synchroPropositionCreneaux != null ? !synchroPropositionCreneaux.equals(that.synchroPropositionCreneaux) : that.synchroPropositionCreneaux != null)
            return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = idOrganisation != null ? idOrganisation.hashCode() : 0;
        result = 31 * result + (nomOrganisation != null ? nomOrganisation.hashCode() : 0);
        result = 31 * result + (canal != null ? canal.hashCode() : 0);
        result = 31 * result + (ecritureComptable != null ? ecritureComptable.hashCode() : 0);
        result = 31 * result + (extensionNdd != null ? extensionNdd.hashCode() : 0);
        result = 31 * result + (produireFacture != null ? produireFacture.hashCode() : 0);
        result = 31 * result + (blocageAgenda != null ? blocageAgenda.hashCode() : 0);
        result = 31 * result + (envoiEmail != null ? envoiEmail.hashCode() : 0);
        result = 31 * result + (envoiFax != null ? envoiFax.hashCode() : 0);
        result = 31 * result + (envoiSms != null ? envoiSms.hashCode() : 0);
        result = 31 * result + (envoiEmailValidationRdv != null ? envoiEmailValidationRdv.hashCode() : 0);
        result = 31 * result + (envoiFaxValidationRdv != null ? envoiFaxValidationRdv.hashCode() : 0);
        result = 31 * result + (envoiSmsValidationRdv != null ? envoiSmsValidationRdv.hashCode() : 0);
        result = 31 * result + (envoiEmailConfirmationRdv != null ? envoiEmailConfirmationRdv.hashCode() : 0);
        result = 31 * result + (envoiFaxConfirmationRdv != null ? envoiFaxConfirmationRdv.hashCode() : 0);
        result = 31 * result + (envoiSmsConfirmationRdv != null ? envoiSmsConfirmationRdv.hashCode() : 0);
        result = 31 * result + (envoiSmsAnnulationRdv != null ? envoiSmsAnnulationRdv.hashCode() : 0);
        result = 31 * result + (filtrerDateParutionAnnuaire != null ? filtrerDateParutionAnnuaire.hashCode() : 0);
        result = 31 * result + (creationRdvParConseillerJusquauSemaine != null ? creationRdvParConseillerJusquauSemaine.hashCode() : 0);
        result = 31 * result + (parametrage != null ? parametrage.hashCode() : 0);
        result = 31 * result + (envoiEmailResiliation != null ? envoiEmailResiliation.hashCode() : 0);
        result = 31 * result + (envoiLettreConfirmationResiliation != null ? envoiLettreConfirmationResiliation.hashCode() : 0);
        result = 31 * result + (propositionCreneauSemaineDebut != null ? propositionCreneauSemaineDebut.hashCode() : 0);
        result = 31 * result + (propositionCreneauSemaineFin != null ? propositionCreneauSemaineFin.hashCode() : 0);
        result = 31 * result + (synchroPropositionCreneaux != null ? synchroPropositionCreneaux.hashCode() : 0);
        return result;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idOrganisation;
    }
}
