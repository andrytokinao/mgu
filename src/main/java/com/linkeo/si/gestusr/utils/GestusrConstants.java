package com.linkeo.si.gestusr.utils;

import com.linkeo.si.commons.configuration.Config;

/**
 * Created by wfarhat on 06/05/2015.
 */
public interface GestusrConstants {

    String locationDeclarationDao = "com.linkeo.si.gestusr.hibernate.dao.DeclarationDao";


    /*
     * ces attributs vont correspondent à des clés dans les files .properties
     */
    String declarationDateCreation = "dateCreation";
    String declarationDateTraitement = "dateTraitement";
    String declarationState = "state";
    String declarationDonnees = "donnees";
    String declarationJiraTicket = "jiraTicket";
    String declarationUidCreateur = "uidCreateur";
    String declarationId = "id";
    String declarationType = "type";
    String userFisrAndLastName = "userFisrAndLastName";
    String creatorFisrAndLastName = "creatorFisrAndLastName";
    String action = "action";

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
    String declarationDataBeanHardware = "hardware";
    String declarationDataBeanSoftware = "software";
    String declarationDataBeanTelLinkeo = "telLinkeo";
    String declarationDataBeanJob = "job";
    String declarationDataBeanOldJob = "oldJob";
    String declarationDataBeanIdCDS = "idCDS";
    String declarationDataBeanDateLeavingLinkeo = "dateLeavingLinkeo";
    String declarationDataBeanPassword = "password";
    String declarationDataBeanDescription = "description";
    String declarationDataBeanLinkeoMail = "linkeoMail";


    String ouCommerciaux = Config.getEnv("gestusr.ldap.ou.commerciaux", "Commerciaux terrain");

    String URl_BASE_TICKET_DEV = Config.getEnv("gestusr.jira.browse.url", "http://jira.linkeo.it:81/browse/");
    String URl_BASE_TICKET_PROD = Config.getEnv("gestusr.jira.browse.url", "http://jira.linkeo.com:81/browse/");

    String EMAIL_SUPPORT = Config.getEnv("gestusr.support.email", "support@linkeo.com");
    String EMAIL_RH = Config.getEnv("gestusr.rh.email", "rh@linkeo.com");

    String EMAIL_DEV = Config.getEnv("gestusr.dev.email", "teddy.villard@linkeo.com");

    String MESSAGE_FIN_TRAITEMENT_SUBJECT = "Création d'un nouveau collaborateur";

    String MESSAGE_RH_SUBJECT_ARRIVEE = "Enregistrement d'un collaborateur";
    String MESSAGE_RH_SUBJECT_DEPART = "Depart d'un collaborateur";

    String MESSAGE_DECLARATIONS_VALIDATION_SUBJECT = "Déclarations d'arrivée à valider";
    String MESSAGE_FIN_TRAITEMENT_UPDATE_SUBJECT = "Modification d'un collaborateur";

    String URl_APP_DEV = "http://si.linkeo.it/gestusr/";
    String URl_APP_PROD = "http://si.linkeo.com/gestusr/";
    /*
     * usersModel non des champs
     * used in DeclarationDepart.java
     *
     */
    String COMMERCIAL_DATEDEPART = "dateDepart";

    String UID_DEV = "tvillard";
}
