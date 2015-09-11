package com.linkeo.si.gestusr.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by wfarhat on 22/05/2015.
 */

public enum JobsList {  // dans le fichier Civilite.java
    //HOME
    TPE("Commercial TPE", "Commercial TPE", 1),
    DOMTOM("Commercial TPE DOM/TOM", "Commercial TPE DOM/TOM", 1),
    CDS("Commercial TPE Chef de Secteur", "Commercial TPE Chef de Secteur", 3, TPE, DOMTOM),
    CDZ("Chef de zone", "Chef de zone", 2, TPE, CDS, DOMTOM),
    DIRCOM_HOME("Directeur Commercial Home", "Directeur Commercial Home", null, CDZ, TPE, CDS, DOMTOM),

    //OFFICE
    COM_AGENCE("Commercial Agence", "Commercial Agence", 1),
    CDV_OFFICE("Chef des ventes Office", "Chef des ventes Office", 6, COM_AGENCE),
    RB("Responsable de Bureau", "Directeur Agence", 5, CDV_OFFICE, COM_AGENCE),
    DA("Directeur Agence", "Directeur Agence", 4, COM_AGENCE, RB, CDV_OFFICE),
    DIRCOM_OFFICE("Directeur Commercial Office", "Directeur Commercial Office", null, CDV_OFFICE, RB, DA, COM_AGENCE);

    private String label;

    private String ldapId;

    private List<JobsList> subJobs = Collections.EMPTY_LIST;

    private Integer idRole;

    private JobsList(String label, String ldapId) {
        this.label = label;
        this.ldapId = ldapId;
    }

    private JobsList(String label, String ldapId, Integer idRole, JobsList... subJobs) {
        this(label, ldapId);
        this.idRole = idRole;
        this.subJobs = Arrays.asList(subJobs);
        //On ajoute aussi l'element a la liste
        //  this.subJobs.add(this);
    }

    public String getLdapId() {
        return this.ldapId;
    }

    public List<JobsList> getSubJobs() {
        return Collections.unmodifiableList(subJobs);
    }

    public static JobsList getJobByName(String name) {

        JobsList[] values = JobsList.values();
        for (JobsList job : values) {
            if (job.getLabel().equals(name)) {
                return job;
            }
        }

        return null;
    }

    public static JobsList getJobByIdRole(Integer idRole) {

        JobsList[] values = JobsList.values();
        for (JobsList job : values) {
            Integer currentIdRole = job.getIdRole();
            if (currentIdRole != null && currentIdRole.equals(idRole)) {
                return job;
            }
        }

        return null;
    }

    public Integer getIdRole() {
        return idRole;
    }

    public String getLabel() {
        return label;
    }
}