package com.linkeo.si.gestusr.utils;

/**
 * Created by wfarhat on 22/05/2015.
 */

public enum JobsList {  // dans le fichier Civilite.java

    TPE("Commercial TPE"), CDS("Commercial TPE Chef de Secteur"), DOMTOM("Commercial TPE DOM/TOM") ;

    private String job ;

    private JobsList(String job) {
        this.job = job ;
    }

    public String getJob() {
        return  this.job ;
    }
}