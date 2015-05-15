package com.linkeo.si.gestusr.utils;

import com.linkeo.si.gestusr.actions.JiraUtilisateurCreation;

import java.util.Date;

/**
 * Created by wfarhat on 06/05/2015.
 */
public class GestusrConstants {

    public final static String locationDeclarationDao ="com.linkeo.si.gestusr.hibernate.dao.DeclarationDao";



    /*
     * ces attributs vont correspondent à des clés dans les files .properties
     */
    public final static String declarationDateCreation ="dateCreation";
    public final static String declarationDateTraitement ="dateTraitement";
    public final static String declarationState ="state";
    public final static String declarationDonnees ="donnees";
    public final static String declarationJiraTicket ="jiraTicket";
    public final static String declarationUidCreateur="uidCreateur";
    public final static String declarationId="id";

    public final static String userFisrAndLastName="userFisrAndLastName";
    public final static String creatorFisrAndLastName="creatorFisrAndLastName";
    public final static String action="action";


    /*
     *  fields of declarationDataBean's name
     */

     public final static String firstNameUserCreate="firstName";
     public final static String lastNameUserCreate="lastName";

    /*
     * Full names package of actions acions
     */
    public final static String basePackageAction="com.linkeo.si.gestusr.actions";


    /*
     * the name of fields in the json data
     */


    public final static String  declarationDataBeanId ="id";
    public final static String declarationDataBeanfirstName="firstName";
    public final static String declarationDataBeanLastNme="lastName";
    public final static String declarationDataBeanAddress="address";
    public final static String declarationDataBeanZip="zip";
    public final static String declarationDataBeanCity="city";
    public final static String declarationDataBeanPersonalMail="personalMail";
    public final static String declarationDataBeanPersonalTel="personalTel";
    public final static String declarationDataBeanPosteOccupe="posteOccupe";
    public final static String declarationDataBeanDateBeginLinkeo="dateBeginLinkeo";
    public final static String declarationDataBeanFirstWeekAccomp="firstWeekAccomp";
    public final static String declarationDataBeanWeekTraining="weekTraining";
    public final static String declarationDataBeanSecondWeekTraing="secondWeekTraing";
    public final static String declarationDataBeanWeekOfRdv="weekOfRdv";
    public final static String declarationDataBeanSingleLaunch="singleLaunch";
    public final static String declarationDataBeanZone="zone";
    public final static String declarationDataBeanDepartement="departement";
    public final static String declarationDataBeanDateOfarrivalParisTraing="dateOfarrivalParisTraing";
    public final static String declarationDataBeanHardware="hardware";
    public final static String declarationDataBeanSoftware="software";
    public final static String declarationDataBeanTelLinkeo="telLinkeo";


    /*
     * todo
     * we put here the specefic data for each action
     */



    /*
     * action
     */

}
