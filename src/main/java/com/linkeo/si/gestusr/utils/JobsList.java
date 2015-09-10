package com.linkeo.si.gestusr.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by wfarhat on 22/05/2015.
 */

public enum JobsList {  // dans le fichier Civilite.java
    //HOME
    TPE("Commercial TPE"),
    DOMTOM("Commercial TPE DOM/TOM"),
    CDS("Commercial TPE Chef de Secteur", TPE, DOMTOM),
    CDZ("Chef de zone", TPE, CDS, DOMTOM),
    DIRCOM_HOME("Directeur Commercial Home", CDZ, TPE, CDS, DOMTOM),

    //OFFICE
    COM_AGENCE("Commercial Agence"),
    CDV_OFFICE("Chef des ventes Office", COM_AGENCE),
    DA("Directeur Agence", COM_AGENCE, CDV_OFFICE),
    DIRCOM_OFFICE("Directeur Commercial Office", CDV_OFFICE, DA, COM_AGENCE);

    private String job;

    private List<JobsList> subJobs = Collections.EMPTY_LIST;

    private JobsList(String job) {
        this.job = job;
    }

    private JobsList(String job, JobsList... subJobs) {
        this(job);
        this.subJobs = Arrays.asList(subJobs);
        //On ajoute aussi l'element a la liste
      //  this.subJobs.add(this);
    }

    public String getJob() {
        return this.job;
    }

    public List<JobsList> getSubJobs() {
        return Collections.unmodifiableList(subJobs);
    }

    public static JobsList getJobByName(String name) {

        JobsList[] values = JobsList.values();
        for (JobsList job : values) {
            if (job.getJob().equals(name)) {
                return job;
            }
        }

        return null;
    }
}