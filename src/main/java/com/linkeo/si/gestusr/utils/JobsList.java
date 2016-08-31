package com.linkeo.si.gestusr.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by wfarhat on 22/05/2015.
 */
//TODO Code Specifique Commercial
public enum JobsList {
    //HOME
    TPE("Commercial TPE", "Commercial TPE", 1, true),
    DOMTOM("Commercial TPE DOM/TOM", "Commercial TPE DOM/TOM", 1, true),
    RD("Responsable departemental", "Commercial TPE Chef de Secteur", 3, true, TPE, DOMTOM),
    DR("Directeur de region", "Chef de zone", 2, true, TPE, RD, DOMTOM),
    DIRCOM_HOME("Directeur Commercial Home", "Directeur Commercial Home", null, true, DR, TPE, RD, DOMTOM),

    //OFFICE
    COM_AGENCE("Commercial Agence", "Commercial Agence", 1, false),
    CDV_OFFICE("Chef des ventes Office", "Chef des ventes Office", 6, false, COM_AGENCE),
    RB("Responsable de Bureau", "Directeur Agence", 5, false, CDV_OFFICE, COM_AGENCE),
    DA("Directeur Agence", "Directeur Agence", 4, false, COM_AGENCE, RB, CDV_OFFICE),
    DIRCOM_OFFICE("Directeur Commercial Office", "Directeur Commercial Office", null, false, CDV_OFFICE, RB, DA, COM_AGENCE),

	// TELEVENTE
	TELEVENDEUR("Televendeur", "Televendeur", 1, true),
	MANAGER_TELEVENDEUR("Manager Televente", "Televendeur", 2, true, TELEVENDEUR);

	private String label;

    private String ldapId;

    private List<JobsList> subJobs = Collections.EMPTY_LIST;

    private Integer idRole;

    private boolean home;

    JobsList(String label, String ldapId, boolean home) {
        this.label = label;
        this.ldapId = ldapId;
        this.home = home;
    }

    JobsList(String label, String ldapId, Integer idRole, boolean home, JobsList... subJobs) {
        this(label, ldapId, home);
        this.idRole = idRole;
        this.subJobs = Arrays.asList(subJobs);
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

    public static JobsList getJobByLdapId(String ldapId) {

        JobsList[] values = JobsList.values();
        for (JobsList job : values) {
            if (job.getLdapId().equals(ldapId)) {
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

    public boolean isHome() {
        return home;
    }

    public JobsList getJobAbove() {
        switch (this) {
            case TPE:
            case DOMTOM:
                return RD;
            case RD:
                return DR;
            case DR:
                return DIRCOM_HOME;
            case COM_AGENCE:
                return CDV_OFFICE;
            case CDV_OFFICE:
                return RB;
            case RB:
                return DA;
            case DA:
                return DIRCOM_OFFICE;
            case TELEVENDEUR:
                return MANAGER_TELEVENDEUR;
            default:
                return null;
        }
    }
}
