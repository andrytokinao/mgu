package com.linkeo.si.gestusr.services;

/**
 * Created by tvillard on 04/09/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.jira.ws.services.beans.TicketUserCreationDataBean;
import com.linkeo.si.jira.ws.services.beans.UserDataBean;
import com.linkeo.si.ws.HttpJsonWebService;
import net.sf.json.JSONObject;
import org.apache.commons.httpclient.NameValuePair;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class JiraService extends HttpJsonWebService<JSONObject> {

    public JiraService() {
        super(new JSONObject());
        // let's use double value for timeouts.
        setConnectionManagerTimeout(3000l);
        setSoTimeout(120000);
    }

    private final static String SERVICE_JIRA_URL_DEV = Config.getEnv("jira.ws.url", "http://si.linkeo.it/jiraws");
    private final static String SERVICE_JIRA_URL_PROD = Config.getEnv("jira.ws.url", "http://si.linkeo.com/jiraws");
    private final static String SERVICE = "service.do";
    private static final String SERVICE_ACTION = "action";
    private static final String REQUEST_ACTION_CREATE_USER = "createJiraUser";
    private static final String REQUEST_ACTION_CREATE_TICKET = "createTicketUserCreation";
    private static final String REQUEST_ACTION_REMOVE_USER_FROM_GROUPS = "removeUserFromGroups";
    private static final String REQUEST_PARAM_MANAGEDBEAN = "ticketdata";
    private static final String REQUEST_PARAM_USER_DATA = "userData";
    private static final String JIRA_USER_DEV = "mgu";
    private static final String JIRA_USER_PROD = "proder";
    private static final String[] JIRA_GROUPS = new String[]{"Linkeo", "Groupe Linkeo"};


    @Override
    public String getUrlBase() {
        String urlToUse = (CoreUtils.isEnvProd() ? SERVICE_JIRA_URL_PROD : SERVICE_JIRA_URL_DEV);
        return (this.urlBase == null ? urlToUse : super.getUrlBase());
    }

    public JSONObject createTicket(String description, String summary, Date dueDate) {
        String uidCreateur = (CoreUtils.isEnvProd() ? JIRA_USER_PROD : JIRA_USER_DEV);
        NameValuePair[] params = encodeParametersForTicketCreation("null", description, summary, uidCreateur, dueDate);
        return super.serviceRequest(SERVICE, null, params);
    }

    public JSONObject updateTicket(String key, String description) {
        NameValuePair[] params = encodeParametersForTicketCreation(key, description, null, null, null);
        return super.serviceRequest(SERVICE, null, params);
    }

    public JSONObject createUser(String uidUser, String email, String fullName, String password) {
        NameValuePair[] params = encodeParametersForUserCreation(uidUser, email, fullName, password);
        return super.serviceRequest(SERVICE, null, params);
    }

    protected static NameValuePair[] encodeParametersForTicketCreation(String key, String description, String summary, String uidCreateur, Date date) {
        List<NameValuePair> parameters = new ArrayList<NameValuePair>();

        TicketUserCreationDataBean ticketData = new TicketUserCreationDataBean(key, description, summary, uidCreateur, date);
        parameters.add(new NameValuePair(SERVICE_ACTION, REQUEST_ACTION_CREATE_TICKET));
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        parameters.add(new NameValuePair(REQUEST_PARAM_MANAGEDBEAN, gson.toJson(ticketData).toString()));

        return parameters.toArray(new NameValuePair[parameters.size()]);
    }

    protected static NameValuePair[] encodeParametersForUserCreation(String uidUser, String email, String fullName, String password) {
        List<NameValuePair> parameters = new ArrayList<NameValuePair>();

        UserDataBean userDataBean = new UserDataBean(uidUser, email, fullName, password, JIRA_GROUPS);
        parameters.add(new NameValuePair(SERVICE_ACTION, REQUEST_ACTION_CREATE_USER));
        parameters.add(new NameValuePair(REQUEST_PARAM_USER_DATA, JSONObject.fromObject(userDataBean).toString()));

        return parameters.toArray(new NameValuePair[parameters.size()]);
    }

    protected static NameValuePair[] encodeParametersForUserModification(String uidUser, String email, String fullName, String password) {
        List<NameValuePair> parameters = new ArrayList<NameValuePair>();

        UserDataBean userDataBean = new UserDataBean(uidUser, email, fullName, password, null);
        parameters.add(new NameValuePair(SERVICE_ACTION, REQUEST_ACTION_CREATE_USER));
        parameters.add(new NameValuePair(REQUEST_PARAM_USER_DATA, JSONObject.fromObject(userDataBean).toString()));

        return parameters.toArray(new NameValuePair[parameters.size()]);
    }

    public JSONObject updateUser(String uidUser, String personalMail, String fullName, String password) {
        NameValuePair[] params = encodeParametersForUserModification(uidUser, personalMail, fullName, password);
        return super.serviceRequest(SERVICE, null, params);
    }

    public JSONObject removeUserFromGroups(String uidUser, String personalMail, String fullName, String password) {
        NameValuePair[] params = encodeParametersForUserRemovalFromGroups(uidUser, personalMail, fullName, password);
        return super.serviceRequest(SERVICE, null, params);
    }

    protected static NameValuePair[] encodeParametersForUserRemovalFromGroups(String uidUser, String email, String fullName, String password) {
        List<NameValuePair> parameters = new ArrayList<NameValuePair>();

        UserDataBean userDataBean = new UserDataBean(uidUser, email, fullName, password, JIRA_GROUPS);
        parameters.add(new NameValuePair(SERVICE_ACTION, REQUEST_ACTION_REMOVE_USER_FROM_GROUPS));
        parameters.add(new NameValuePair(REQUEST_PARAM_USER_DATA, JSONObject.fromObject(userDataBean).toString()));

        return parameters.toArray(new NameValuePair[parameters.size()]);
    }
}