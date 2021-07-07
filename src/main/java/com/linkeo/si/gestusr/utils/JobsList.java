package com.linkeo.si.gestusr.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by wfarhat on 22/05/2015.
 */
//TODO Code Specifique Commercial
public enum JobsList {
    //HOME
//    @Deprecated TPE(true, "Commercial Home", "Commercial TPE", 1, true, false),
//    @Deprecated DOMTOM(true, "Commercial DOM/TOM Home", "Commercial TPE DOM/TOM", 1, true, false),
//    @Deprecated RD(true, "Responsable departemental Home", "Commercial TPE Chef de Secteur", 3, true, false, TPE, DOMTOM),
//    @Deprecated DR(true, "Directeur de region Home", "Chef de zone", 2, true, false, TPE, RD, DOMTOM),
//    @Deprecated DIRCOM_HOME(true, "Directeur Commercial Home", "Directeur Commercial Home", null, true, false, DR, TPE, RD, DOMTOM),
//
//    //OFFICE
//    @Deprecated COM_AGENCE(true, "Commercial Office", "Commercial Agence", 1, false, false),
//    @Deprecated CDV_OFFICE(true, "Chef des ventes Office", "Chef des ventes Office", 6, false, false, COM_AGENCE),
//    @Deprecated RB(true, "Responsable de Bureau Office", "Directeur Agence", 5, false, false, CDV_OFFICE, COM_AGENCE),
//    @Deprecated DA(true, "Directeur Agence Office", "Directeur Agence", 4, false, false, COM_AGENCE, RB, CDV_OFFICE),
//    @Deprecated DIRCOM_OFFICE(true, "Directeur Commercial Office", "Directeur Commercial Office", null, false, false, CDV_OFFICE, RB, DA, COM_AGENCE),
//
//    //FRANCE
//    COM_FRANCE("Commercial France", "France - Commercial", 1, false, true),
//    TECHNICOCOM_FRANCE("Technico-commercial France", "France - TechnicoCommercial", 1, false, true, true),
//    DOMTOM_FRANCE("Commercial DOM/TOM France", "Commercial TPE DOM/TOM", 1, false, true),
//    RB_ADJOINT_FRANCE("Responsable adjoint de Bureau France", "France - Responsable de Bureau Adjoint - RBA", 7, false, true,   COM_FRANCE, DOMTOM_FRANCE, TECHNICOCOM_FRANCE),
//    RB_FRANCE("Responsable de Bureau France", "France - Responsable de Bureau - RB", 3, false, true,                            COM_FRANCE, DOMTOM_FRANCE, TECHNICOCOM_FRANCE, RB_ADJOINT_FRANCE),
//    DR_FRANCE("Directeur Regional France", "France - Directeur de Region - DR", 2, false, true,                                 COM_FRANCE, DOMTOM_FRANCE, TECHNICOCOM_FRANCE, RB_ADJOINT_FRANCE, RB_FRANCE),
//    DIRCOM_FRANCE("Directeur Commercial France", "Directeur Commercial France", null, false, true,                              COM_FRANCE, DOMTOM_FRANCE, TECHNICOCOM_FRANCE, RB_ADJOINT_FRANCE, RB_FRANCE, DR_FRANCE),
//
//	// TELEVENTE
//	TELEVENDEUR("Televendeur", "Televendeur", 1, false, false),
//	MANAGER_TELEVENDEUR("Manager Televente", "Televendeur", 2, false, false, TELEVENDEUR);
//
//	private String label;
//    private String ldapId;
//
//    private List<JobsList> subJobs = Collections.EMPTY_LIST;
//
//    private Integer idRole;
//
//    private boolean isDeprecatedJob;
//
//    private boolean home;
//    private boolean france;
//    private boolean isTechnicoCommercial;
//
//    JobsList(boolean isDeprecatedJob, String label, String ldapId, boolean home, boolean france) {
//        this.label = label;
//        this.ldapId = ldapId;
//        this.home = home;
//        this.france = france;
//        this.isDeprecatedJob = isDeprecatedJob;
//    }
//
//    JobsList(String label, String ldapId, Integer idRole, boolean home, boolean france, boolean isTechnicoCommercial, JobsList... subJobs) {
//        this(false, label, ldapId, idRole, home, france, subJobs);
//        this.isTechnicoCommercial = isTechnicoCommercial;
//    }
//
//    JobsList(boolean isDeprecatedJob, String label, String ldapId, Integer idRole, boolean home, boolean france, boolean isTechnicoCommercial, JobsList... subJobs) {
//        this(isDeprecatedJob, label, ldapId, idRole, home, france, subJobs);
//        this.isTechnicoCommercial = isTechnicoCommercial;
//    }
//
//    JobsList(boolean isDeprecatedJob, String label, String ldapId, Integer idRole, boolean home, boolean france, JobsList... subJobs) {
//        this(isDeprecatedJob, label, ldapId, home, france);
//        this.idRole = idRole;
//        this.subJobs = Arrays.asList(subJobs);
//    }
//
//    JobsList(String label, String ldapId, Integer idRole, boolean home, boolean france, JobsList... subJobs) {
//        this(false, label, ldapId, home, france);
//        this.idRole = idRole;
//        this.subJobs = Arrays.asList(subJobs);
//    }
//
//    public String getLdapId() {
//        return this.ldapId;
//    }
//
//    public List<JobsList> getSubJobs() {
//        return Collections.unmodifiableList(subJobs);
//    }
//
//    // get job by constant name
//    public static JobsList getJobByName(String name) {
//        JobsList[] values = JobsList.values();
//        for (JobsList job : values) {
//            if (StringUtils.equalsIgnoreCase(job.name(), name)) {
//                return job;
//            }
//        }
//        return null;
//    }
//
//    public static JobsList getJobByLabel(String name) {
//        JobsList[] values = JobsList.values();
//        for (JobsList job : values) {
//            if (StringUtils.equalsIgnoreCase(job.getLabel(), name)) {
//                return job;
//            }
//        }
//        return null;
//    }
//
//    public static JobsList getJobByLdapId(String ldapId) {
//        JobsList[] values = JobsList.values();
//        for (JobsList job : values) {
//            if (job.getLdapId().equals(ldapId) && !job.isDeprecatedJob()) {
//                return job;
//            }
//        }
//        // not found. Let's retry with deprecated jobs
//        for (JobsList job : values) {
//            if (job.getLdapId().equals(ldapId)) {
//                return job;
//            }
//        }
//        return null;
//    }
//
//    public static JobsList getJobByIdRole(Integer idRole) {
//
//        JobsList[] values = JobsList.values();
//        for (JobsList job : values) {
//            Integer currentIdRole = job.getIdRole();
//            if (currentIdRole != null && currentIdRole.equals(idRole)  && !job.isDeprecatedJob()) {
//                return job;
//            }
//        }
//        // not found. Let's retry with deprecated jobs
//        for (JobsList job : values) {
//            Integer currentIdRole = job.getIdRole();
//            if (currentIdRole != null && currentIdRole.equals(idRole)) {
//                return job;
//            }
//        }
//
//        return null;
//    }
//
//    public Integer getIdRole() {
//        return idRole;
//    }
//
//    public String getLabel() {
//        return label;
//    }
//
//    public boolean isHome() {
//        return home;
//    }
//    public boolean isTechnicoCommercial() {
//        return isTechnicoCommercial;
//    }
//    public boolean isFrance() {
//        return france;
//    }
//
//    public JobsList getJobAbove() {
//        switch (this) {
//            case TPE:
//            case DOMTOM:
//                return RD;
//            case RD:
//                return DR;
//            case DR:
//                return DIRCOM_HOME;
//
//            case COM_AGENCE:
//                return CDV_OFFICE;
//            case CDV_OFFICE:
//                return RB;
//            case RB:
//                return DA;
//            case DA:
//                return DIRCOM_OFFICE;
//
//            case COM_FRANCE:
//            case DOMTOM_FRANCE:
//            case TECHNICOCOM_FRANCE:
//                return RB_FRANCE;
//            case RB_FRANCE:
//            case RB_ADJOINT_FRANCE:
//                return DR_FRANCE;
//            case DR_FRANCE:
//                return DIRCOM_FRANCE;
//
//            case TELEVENDEUR:
//                return MANAGER_TELEVENDEUR;
//
//            case MANAGER_TELEVENDEUR:
//                return DIRCOM_FRANCE;
//
//            default:
//                return null;
//        }
//    }
//
//    public boolean isDeprecatedJob() {
//        return isDeprecatedJob;
//    }
}
