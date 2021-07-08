package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;

@Entity
@Table(name = "job")
public class Job extends GenericEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_job")
    @NonVisual
    private Long idJob;

    @Basic
    @Column(name = "label_job")
    private String labelJob;

    @Basic
    @Column(name = "intitule_job_ldap")
    private String intituleJobLdap;

    @Basic
    @Column(name = "job_actif")
    private Integer jobActif;

    @Basic
    @Column(name = "id_role_commercial")
    private Integer idRole;

    @Basic
    @Column(name = "id_above")
    private Long above;

    @Basic
    @Column(name = "id_organisation")
    private Integer organisation;

    @Basic
    @Column(name = "job_name")
    private String jobName;

    @Basic
    @Column(name = "type_utilisateur")
    private String typeUtilisateur;

    @Basic
    @Column(name = "id_profil_commerciale")
    private Integer profilCommerciale;

    public Long getIdJob() {
        return idJob;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idJob;
    }

    public String getLabelJob() {
        return labelJob;
    }

    public void setLabelJob(String labelJob) {
        this.labelJob = labelJob;
    }

    public String getIntituleJobLdap() {
        return intituleJobLdap;
    }

    public void setIntituleJobLdap(String intituleJobLdap) {
        this.intituleJobLdap = intituleJobLdap;
    }

    public Integer getJobActif() {
        return jobActif;
    }

    public void setJobActif(Integer jobActif) {
        this.jobActif = jobActif;
    }

    public Integer getIdRole() {
        return idRole;
    }

    public void setIdRole(Integer idRole) {
        this.idRole = idRole;
    }

    public Long getAbove() {
        return above;
    }

    public void setAbove(Long above) {
        this.above = above;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getTypeUtilisateur() {
        return typeUtilisateur;
    }

    public void setTypeUtilisateur(String typeUtilisateur) {
        this.typeUtilisateur = typeUtilisateur;
    }

    public Integer getProfilCommerciale() {
        return profilCommerciale;
    }

    public void setProfilCommerciale(Integer profilCommerciale) {
        this.profilCommerciale = profilCommerciale;
    }

    public Integer getOrganisation() {
        return organisation;
    }

    public void setOrganisation(Integer organisation) {
        this.organisation = organisation;
    }
}
