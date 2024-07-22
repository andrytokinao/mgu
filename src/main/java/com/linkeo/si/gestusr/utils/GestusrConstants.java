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
    String declarationDataBeanDateOfarrivalParisTraing = "dateOfarrivalParisTraining";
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

    // samba
    String declarationDataBeanSambaSID = "sambaSID";
    String declarationDataBeanSambaAcctFlags  = "sambaAcctFlags";
    String declarationDataBeanSambaDomainName = "sambaDomainName";
    String declarationDataBeanSambaNTPassword = "sambaNTPassword";
    String declarationDataBeanSambaPrimaryGroupSID = "sambaPrimaryGroupSID";
    String declarationDataBeanSambaPwdLastSet = "sambaPwdLastSet";

    //PosixAccount
    String declarationDataBeanUidNumber = "uidNumber";
    String declarationDataBeanGidNumber = "gidNUmber";
    String declarationDataBeanHomeDirectory  ="homeDirectory";

    // confusing
    String JIRA_URL_TICKET = Config.getEnv("jira.urlTicket", "http://jira.linkeo.com/browse/");
    String EMAIL_SUPPORT = Config.getEnv("mgu.support.email", "support@linkeo.com");
    String EMAIL_ARRIVE_COM_FR = Config.getEnv("mgu.arrivee.com.fr.email", "arrivee-commercial@linkeo.com");
    String EMAIL_DEPART_COM_FR = Config.getEnv("mgu.depart.com.fr.email", "depart-commercial@linkeo.com");
    String EMAIL_ARRIVE_COM_CA = Config.getEnv("mgu.arrivee.com.ca.email", "arrivee-ca@linkeo.com");
    String EMAIL_DEPART_COM_CA = Config.getEnv("mgu.depart.com.ca.email", "depart-ca@linkeo.com");
    String EMAIL_ARRIVE_COM_US = Config.getEnv("mgu.arrivee.com.us.email", "arrivee-us@linkeo.com");
    String EMAIL_DEPART_COM_US = Config.getEnv("mgu.depart.com.us.email", " departure-us@linkeo.com");
    String EMAIL_CDA = Config.getEnv("mgu.cda.email", "mathilde.payebien@linkeo.com");
    String EMAIL_DEV = Config.getEnv("mgu.dev.email", "miara.ramanitriniaina@linkeo.com");

    String EMAIL_CDA = Config.getEnv("mgu.cda.email", "antoine.rabenirina@linkeo.com");
    String EMAIL_DEV = Config.getEnv("mgu.dev.email", "antoine.rabenirina@linkeo.com");
    String EMAIL_DE_TEST = Config.getEnv("mgu.dev.email", "antoine.rabenirina@testlinkeo.com");
    String EMAIL_CDA = Config.getEnv("mgu.cda.email", "miara.ramanitriniaina@linkeo.com");
    String EMAIL_DEV = Config.getEnv("mgu.dev.email", "miara.ramanitriniaina@linkeo.com");

    String MESSAGE_SUBJECT_ARRIVEE = "Enregistrement d'un collaborateur";
    String MESSAGE_SUBJECT_DEPART = "Départ d'un collaborateur";
    String MESSAGE_DECLARATIONS_VALIDATION_SUBJECT_PATTERN = "[MGU%s] Déclarations d'arrivée à valider";
    String MESSAGE_FIN_TRAITEMENT_UPDATE_SUBJECT_PATTERN = "[MGU%s] Modification d'un collaborateur";
    String URl_APP_DEV = Config.getEnv("mgu.url.app.it","http://si.linkeo.it/mgu/");
    String URl_APP_PROD = Config.getEnv("mgu.url.app.com","http://si.linkeo.com/mgu/");
    String SEND_MAIL_REPORT_FROM = Config.getEnv("mgu.jobs.error.send_mail_report.from", "mgu@linkeo.com");
    String SEND_MAIL_REPORT_TO = Config.getEnv("mgu.jobs.error.send_mail_report.to", "miara.ramanitriniaina@linkeo.com");
    static final String EMAIL_SUPPORT_SUBJECT = "MGU: Rapport d'erreurs d'exécution";

    String RESPONSABLE_BUREAU = "RESP_BUREAU";
    String RESPONSABLE_BUREAU_ADJOINT = "RESP_ADJOIND_BUREAU";
    String DIRECTEUR_REGIONAL = "DIR_REGION";
    String COMMERCIAL = "COMMERCIAL";
    String HELO_MAIL_IT = Config.getEnv("mgu.host.mail.it", "si-mgu.linkeo.it");
    String HELO_MAIL_PROD = Config.getEnv("mgu.host.mail.prod", "si-mgu.linkeo.intra");

    String DEFAULT_GID_NUMBER = "1101";


    String DEFAULT_SAMBA_DOMAIN_NAME = "SMB-QG";
    String SAMBA_SID_SERVER = "S-1-5-21-3827710982-351117071-1632620213-";
    String DEFAULT_SAMBA_PRIMARY_GROUP_SID = "S-1-5-21-3827710982-351117071-1632620213-3203";
    // cn=qg_rd, sambaSI=S-1-5-21-3827710982-351117071-1632620213-21033
    // cn=linkeo, sambaSID=S-1-5-21-3827710982-351117071-1632620213-3203
}
