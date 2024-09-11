package com.linkeo.si.gestusr.utils;

import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSON;
import net.sf.json.JSONNull;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.util.Date;

import static com.linkeo.si.gestusr.utils.GestusrConstants.*;

public class JsonDataBeanUtils {

    /**
     * Safe get field value from jsonObject as string
     * @param jsonObject
     * @param fieldName
     * @return null if absent or "null" else return value as string
     */
    public static String getDataField(JSONObject jsonObject, String fieldName) {
        if (jsonObject == null || !jsonObject.containsKey(fieldName))
            return null;
        Object fieldValue = jsonObject.get(fieldName);
        if (fieldValue == null || fieldValue instanceof JSONNull)
            return null;
        if (fieldValue instanceof String) {
            String value = (String) fieldValue;
            if (StringUtils.equalsIgnoreCase(value, "null"))
                return null;
            return value;
        }
        return fieldValue.toString();
    }

    /**
     * Safe get field value from JsonObject or given Default value if null or absent
     * @param jsonObject
     * @param fieldName
     * @param valDefault
     * @return
     */
    public static String getDataFieldOrDefault(JSONObject jsonObject, String fieldName, String valDefault) {
        String value = getDataField(jsonObject, fieldName);
        return value == null ? valDefault : value;
    }

    /**
     * Safe get field value from JsonObject or empty string if null or absent
     * @param jsonObject
     * @param fieldName
     * @return
     */
    public static String getDataFieldOrEmpty(JSONObject jsonObject, String fieldName) {
        return getDataFieldOrDefault(jsonObject, fieldName, "");
    }

    /**
     * Safe get field value from JsonObject and parse it if numerical
     * @param jsonObject
     * @param fieldName
     * @return 0 if null or absent
     */
    public static int getDataFieldAsInt(JSONObject jsonObject, String fieldName) {
        String fieldValue = getDataField(jsonObject, fieldName);
        if (StringUtils.isEmpty(fieldValue))
            return 0;
        try {
            return Integer.parseInt(fieldValue);
        } catch (NumberFormatException e) {
        }
        return 0;
    }

    /**
     * Safe get field value from JsonObject and parse it as date if not null
     * @param jsonObject
     * @param fieldName
     * @return
     */
    public static Date getDataFieldAsDate(JSONObject jsonObject, String fieldName) {
        String dateValue = getDataField(jsonObject, fieldName);
        if (StringUtils.isNotEmpty(dateValue)) {
            Date date = DateUtils.parseDate(dateValue, "yyyy-MM-dd'T'HH:mm:ssz");
            if (date == null) {
                // it seems that arrivalDate is not formatted properly. Let's try with predefined formats...
                date = DateUtils.parseDate(dateValue);
            }
            return date;
        }
        return null;
    }

    /*
       FROM HERE, shortcut function to get known field from json object
     */

    public static String getDataBeanDecryptedPassword(JSONObject jsonObject) {
        return Utils.decrypt(getDataFieldOrEmpty(jsonObject, declarationDataBeanPassword).trim());
    }

    public static String getDataBeanJob(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanJob).trim();
    }

    public static String getDataBeanOldJob(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanOldJob).trim();
    }

    public static String getDataBeanFirstName(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, GestusrConstants.declarationDataBeanfirstName).trim();
    }

    public static String getDataBeanLastName(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, GestusrConstants.declarationDataBeanLastName).trim();
    }

    public static String getDataBeanFullName(JSONObject jsonObject) {
        String ret = getDataBeanFirstName(jsonObject) + " " + getDataBeanLastName(jsonObject);
        return ret.trim();
    }

    public static int getDataBeanZone(JSONObject jsonObject) {
        return getDataFieldAsInt(jsonObject, GestusrConstants.declarationDataBeanZone);
    }

    public static String getDataBeanLinkeoEmail(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, GestusrConstants.declarationDataBeanLinkeoMail).trim();
    }

    public static Date getDataBeanDateLeavingLinkeo(JSONObject jsonObject) {
        return getDataFieldAsDate(jsonObject, declarationDataBeanDateLeavingLinkeo);
    }

    public static String getDataBeanTelLinkeo(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanTelLinkeo).trim();
    }

    public static String getDataBeanPays(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanPays).trim();
    }

    public static String getDataBeanZip(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanZip).trim();
    }

    public static String getDataBeanLogin(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanLogin).trim();
    }

    public static int getDataBeanIdBureau(JSONObject jsonObject) {
        return getDataFieldAsInt(jsonObject, GestusrConstants.declarationDataBeanIdBureau);
    }

    public static String getDataBeanAddress(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanAddress).trim();
    }

    public static String getDataBeanUidResponsableOrRemplacant(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationUidResponsableOrRemplacant).trim();
    }

    public static String getDataBeanDescription(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanDescription).trim();
    }

    public static String getDataBeanCity(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanCity).trim();
    }

    public static boolean getDataMailRedirection(JSONObject jsonObject) {
        return Boolean.parseBoolean(getDataFieldOrDefault(jsonObject, declarationDataBeanMailRedirection, "0").trim());
    }

    public static String getDataBeanPersonnalEmail(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanPersonalMail).trim();
    }

    public static Date getDataBeanDateBeginLinkeo(JSONObject jsonObject) {
        return getDataFieldAsDate(jsonObject, declarationDataBeanDateBeginLinkeo);
    }

    public static String getDataBeanUidUser(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanUid).trim();
    }

    // SAMBA
    public static String getDataBeanSambaSID(JSONObject jsonObject) {
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanSambaSID).trim();
    }

    public static String getDataBeanSambaAcctFlags(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanSambaAcctFlags).trim();
    }

    public static String getDataBeanSambaDomainName(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanSambaDomainName).trim();
    }

    public static String getDataBeanSambaNTPassword(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanSambaNTPassword).trim();
    }

    public static String getDataBeanSambaPrimaryGroupSID(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanSambaPrimaryGroupSID).trim();
    }

    public static String getDataBeanSambaPwdLastSet(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanSambaPwdLastSet).trim();
    }

    public static String getDataBeanUidNumber(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanUidNumber).trim();
    }

    public static String getDataBeanGidNumber(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject, declarationDataBeanGidNumber).trim();
    }
    public static String getDataBeanHomeDirectory(JSONObject jsonObject){
        return getDataFieldOrEmpty(jsonObject,declarationDataBeanHomeDirectory).trim();
    }
}
