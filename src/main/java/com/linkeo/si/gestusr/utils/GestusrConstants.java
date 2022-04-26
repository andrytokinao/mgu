package com.linkeo.si.gestusr.utils;

import com.linkeo.si.commons.configuration.Config;

/**
 * Created by wfarhat on 06/05/2015.
 */
public interface GestusrConstants {

    /*
     * ces attributs vont correspondent à des clés dans les files .properties
     */
    String declarationDateCreation = "dateCreation";
    String declarationDateTraitement = "dateTraitement";
    String declarationState = "state";
    String declarationDonnees = "donnees";
    String declarationJiraTicket = "jiraTicket";
    String declarationUidCreateur = "uidCreateur";
    String declarationUidUser = "uidUser";
    String declarationId = "id";
    String declarationType = "type";
    String userFisrAndLastName = "userFisrAndLastName";
    String creatorFisrAndLastName = "creatorFisrAndLastName";
    String action = "action";
    String selection = "selection";

    /*
     * Full names package of actions acions
     */
    String basePackageAction = "com.linkeo.si.gestusr.actions";

    /*
     * the name of fields in the json data
     */
    String declarationDataBeanId = "id";
    String declarationDataBeanfirstName = "firstName";
    String declarationDataBeanLastName = "lastName";
    String declarationDataBeanAddress = "address";
    String declarationDataBeanZip = "zip";
    String declarationDataBeanCity = "city";
    String declarationDataBeanPays = "pays";
    String declarationDataBeanPersonalMail = "personalMail";
    String declarationDataBeanPersonalTel = "personalTel";
    String declarationDataBeanDateBeginLinkeo = "dateBeginLinkeo";
    String declarationDataBeanFirstWeekAccomp = "firstWeekAccomp";
    String declarationDataBeanWeekTraining = "weekTraining";
    String declarationDataBeanSecondWeekTraing = "secondWeekTraing";
    String declarationDataBeanWeekOfRdv = "weekOfRdv";
    String declarationDataBeanSingleLaunch = "singleLaunch";
    String declarationDataBeanZone = "zone";
    String declarationDataBeanDepartement = "departement";
    String declarationDataBeanDateOfarrivalParisTraing = "dateOfarrivalParisTraing";
    String declarationDataBeanTelLinkeo = "telLinkeo";
    String declarationDataBeanJob = "job";
    String declarationDataBeanOldJob = "oldJob";
    String declarationDataBeanIdCDS = "idCDS";
    String declarationDataBeanIdBureau = "bureau";
    String declarationDataBeanDateLeavingLinkeo = "dateLeavingLinkeo";
    String declarationDataBeanPassword = "password";
    String declarationDataBeanDescription = "description";
    String declarationDataBeanLinkeoMail = "linkeoMail";
    String declarationUidResponsableOrRemplacant = "uidResponsableOrRemplacant";
    String declarationDataBeanLogin = "login";
    String declarationDataBeanMailRedirection = "mailRedirection";
    String declarationDataBeanUid = "uid";

    String ouCommerciaux = Config.getEnv("mgu.ldap.ou.commerciaux", "Commerciaux terrain");

    // confusing
    String JIRA_URL_TICKET = Config.getEnv("jira.urlTicket", "http://jira.linkeo.com/browse/");

    String EMAIL_SUPPORT = Config.getEnv("mgu.support.email", "support@linkeo.com");
    String EMAIL_ARRIVE_COM_FR = Config.getEnv("mgu.arrivee.com.fr.email", "arrivee-commercial@linkeo.com");
    String EMAIL_DEPART_COM_FR = Config.getEnv("mgu.depart.com.fr.email", "depart-commercial@linkeo.com");

    String EMAIL_ARRIVE_COM_CA = Config.getEnv("mgu.arrivee.com.ca.email", "arrivee-ca@linkeo.com");
    String EMAIL_DEPART_COM_CA = Config.getEnv("mgu.depart.com.ca.email", "depart-ca@linkeo.com");

    String EMAIL_ARRIVE_COM_US = Config.getEnv("mgu.arrivee.com.us.email", "arrivee-us@linkeo.com");
    String EMAIL_DEPART_COM_US = Config.getEnv("mgu.depart.com.us.email", " departure-us@linkeo.com");


    String EMAIL_RH = Config.getEnv("mgu.rh.email", "rh@linkeo.com");
    String EMAIL_CDA = Config.getEnv("mgu.cda.email", "mathilde.payebien@linkeo.com");

    String EMAIL_DEV = Config.getEnv("mgu.dev.email", "nantenaina.randrianandrasana@linkeo.com");


    String MESSAGE_SUBJECT_ARRIVEE = "Enregistrement d'un collaborateur";
    String MESSAGE_SUBJECT_DEPART = "Départ d'un collaborateur";

    String MESSAGE_DECLARATIONS_VALIDATION_SUBJECT_PATTERN = "[MGU%s] Déclarations d'arrivée à valider";
    String MESSAGE_FIN_TRAITEMENT_UPDATE_SUBJECT_PATTERN = "[MGU%s] Modification d'un collaborateur";

    String URl_APP_DEV = "http://si.linkeo.it/mgu/";
    String URl_APP_PROD = "http://si.linkeo.com/mgu/";

    String SEND_MAIL_REPORT_FROM = Config.getEnv("mgu.jobs.error.send_mail_report.from", "mgu@linkeo.com");
    String SEND_MAIL_REPORT_TO = Config.getEnv("mgu.jobs.error.send_mail_report.to", "franck.rabaliharitovo@linkeo.com");
    static final String EMAIL_SUPPORT_SUBJECT = "MGU: Rapport d'erreurs d'exécution";

    String RESPONSABLE_BUREAU = "RESP_BUREAU";
    String RESPONSABLE_BUREAU_ADJOINT = "RESP_ADJOIND_BUREAU";
    String DIRECTEUR_REGIONAL = "DIR_REGION";
    String COMMERCIAL = "COMMERCIAL";

    String HELO_MAIL_IT = Config.getEnv("mgu.host.mail.it", "si-mgu.linkeo.it");
    String HELO_MAIL_PROD = Config.getEnv("mgu.host.mail.prod", "si-mgu.linkeo.intra");
}
