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
    String declarationType ="type";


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
    String declarationDataBeanPosteOccupe = "posteOccupe";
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

    String ouCommerciaux = Config.getEnv("gestusr.ldap.ou.commerciaux", "Commerciaux terrain");


    String JIRA_WS_BASE_URL = Config.getEnv("gestusr.jiraws.baseUrl", "http://localhost:8081/jiraws/service.do");
    String PREFIX_URL_CREATE_USER = JIRA_WS_BASE_URL + "?&action=createJiraUser&userData=";
    String PREFIX_URL_CREATE_TICKET = JIRA_WS_BASE_URL + "?&action=createTicketUserCreation&ticketdata=";

    String URl_BASE_TICKET = Config.getEnv("gestusr.jira.browse.url", "http://jira.linkeo.it:81/browse/");

    String EMAIL_SUPPORT = Config.getEnv("gestusr.support.email", "support@linkeo.com");
    String EMAIL_RH = Config.getEnv("gestusr.rh.email", "rh@linkeo.com");

    /*
     * todo
     * messga to send to manager
     */
    String MESSAGE_FIN_TRAITEMENT = "Le commercial a été créé";
    String MESSAGE_FIN_TRAITEMENT_SUBJECT = "création d'un nouveau commercial";


    /*
     * send email
     * fixme
     * change RH email
     */
    String MESSAGE_RH_SUBJECT_ARRIVEE = "arrivée commercial";
    String MESSAGE_RH_SUBJECT_DEPART = "depart commercial";


    /*
     * usersModel non des champs
     * used in DeclarationDepart.java
     *
     */
    String  COMMERCIAL_DATEDEPART = "dateDepart";

}
