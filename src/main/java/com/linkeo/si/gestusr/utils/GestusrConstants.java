package com.linkeo.si.gestusr.utils;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.actions.JiraUtilisateurCreation;

import java.util.Date;

/**
 * Created by wfarhat on 06/05/2015.
 */
public class GestusrConstants {

    public final static String locationDeclarationDao = "com.linkeo.si.gestusr.hibernate.dao.DeclarationDao";


    /*
     * ces attributs vont correspondent à des clés dans les files .properties
     */
    public final static String declarationDateCreation = "dateCreation";
    public final static String declarationDateTraitement = "dateTraitement";
    public final static String declarationState = "state";
    public final static String declarationDonnees = "donnees";
    public final static String declarationJiraTicket = "jiraTicket";
    public final static String declarationUidCreateur = "uidCreateur";
    public final static String declarationId = "id";
    public final static String declarationType ="type";


    public final static String userFisrAndLastName = "userFisrAndLastName";
    public final static String creatorFisrAndLastName = "creatorFisrAndLastName";
    public final static String action = "action";


    /*
     * Full names package of actions acions
     */
    public final static String basePackageAction = "com.linkeo.si.gestusr.actions";


    /*
     * the name of fields in the json data
     */


    public final static String declarationDataBeanId = "id";
    public final static String declarationDataBeanfirstName = "firstName";
    public final static String declarationDataBeanLastName = "lastName";
    public final static String declarationDataBeanAddress = "address";
    public final static String declarationDataBeanZip = "zip";
    public final static String declarationDataBeanCity = "city";
    public final static String declarationDataBeanPersonalMail = "personalMail";
    public final static String declarationDataBeanPersonalTel = "personalTel";
    public final static String declarationDataBeanPosteOccupe = "posteOccupe";
    public final static String declarationDataBeanDateBeginLinkeo = "dateBeginLinkeo";
    public final static String declarationDataBeanFirstWeekAccomp = "firstWeekAccomp";
    public final static String declarationDataBeanWeekTraining = "weekTraining";
    public final static String declarationDataBeanSecondWeekTraing = "secondWeekTraing";
    public final static String declarationDataBeanWeekOfRdv = "weekOfRdv";
    public final static String declarationDataBeanSingleLaunch = "singleLaunch";
    public final static String declarationDataBeanZone = "zone";
    public final static String declarationDataBeanDepartement = "departement";
    public final static String declarationDataBeanDateOfarrivalParisTraing = "dateOfarrivalParisTraing";
    public final static String declarationDataBeanHardware = "hardware";
    public final static String declarationDataBeanSoftware = "software";
    public final static String declarationDataBeanTelLinkeo = "telLinkeo";
    public final static String declarationDataBeanJob = "job";

    public final static String ouCommerciaux = "Commerciaux terrain";

    /*
     * paramètres appel webservices
     * fixme
     * to be changed
     */

    public final static String PREFIX_URL_CREATE_USER = "http://localhost:8081/jiraws/service.do?&action=createJiraUser&userData=";

    public final static String PREFIX_URL_CREATE_TICKET = "http://localhost:8081/jiraws/service.do?&action=createTicketUserCreation&ticketdata=";


    public final static String EMAIL_SUPPORT = "support@linkeo.com";
    /*
     * todo
     * messga to send to manager
     */

    public final static String MESSAGE_FIN_TRAITEMENT = "Le commercial a été cré";
    public final static String MESSAGE_FIN_TRAITEMENT_SUBJECT = "création d'un nouveau commercial";
    public final static String URl_BASE_TICKET = "http://jira.linkeo.it:81/browse/";

    /*
     * send email
     * fixme
     * change RH email
     */
    public final static String MESSAGE_RH_SUBJECT_COME = "nouveau commercial";
    public final static String  MESSAGE_RH_ADDRESS = "walid.farhat@linkeo.com";

    public final static String  MESSAGE_RH_SUBJECT_DEPART = "depart commercial";



    /*
     * usersModel non des champs
     * used in DeclarationDepart.java
     *
     */
    public final static String  COMMERCIAL_DATEDEPART = "dateDepart";





}