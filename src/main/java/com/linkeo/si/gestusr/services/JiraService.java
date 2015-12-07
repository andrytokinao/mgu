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
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import com.linkeo.si.jiraClientConnector.JiraClientConnectorConstants;
import com.linkeo.si.jiraClientConnector.exception.JiraException;
import com.linkeo.si.ws.HttpJsonWebService;
import com.reserveamerica.commons.ServiceLocatorException;
import com.reserveamerica.jirarmi.beans.issue.IssueDetailsRemote;
import com.reserveamerica.jirarmi.beans.issue.IssueRemote;
import com.reserveamerica.jirarmi.beans.issue.IssueTypeRemote;
import com.reserveamerica.jirarmi.beans.project.ProjectRemote;
import com.reserveamerica.jirarmi.beans.search.FreeTextParameterRemote;
import com.reserveamerica.jirarmi.beans.search.SearchRequestRemote;
import net.sf.json.JSONObject;
import org.apache.commons.httpclient.NameValuePair;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class JiraService extends HttpJsonWebService<JSONObject> {

    private final static String SERVICE_JIRA_URL_DEV = Config.getEnv("jira.ws.url", "http://si.linkeo.it/jiraws");
    private final static String SERVICE_JIRA_URL_PROD = Config.getEnv("jira.ws.url", "http://si.linkeo.com/jiraws");
    private final static String SERVICE = "service.do";
    private static final String SERVICE_ACTION = "action";
    private static final String REQUEST_ACTION_CREATE_USER = "createJiraUser";
    private static final String REQUEST_ACTION_CREATE_TICKET = "createTicketUserCreation";
    private static final String REQUEST_ACTION_REMOVE_USER_FROM_GROUPS = "removeUserFromGroups";
    private static final String REQUEST_PARAM_MANAGEDBEAN = "ticketdata";
    private static final String REQUEST_PARAM_USER_DATA = "userData";
    private static final String JIRA_USER_PRODER = "proder";
    private static final String JIRA_USER_ASSIGNEE_PROD = "stephane.marcq@linkeo.com";
    private static final String JIRA_USER_ASSIGNEE_DEV = "teddy.villard";
    private static final String[] JIRA_GROUPS = new String[]{"Linkeo", "Groupe Linkeo"};

    public JiraService() {
        super(new JSONObject());
        // let's use double value for timeouts.
        setConnectionManagerTimeout(3000l);
        setSoTimeout(120000);
    }


    @Override
    public String getUrlBase() {
        String urlToUse = (CoreUtils.isEnvProd() ? SERVICE_JIRA_URL_PROD : SERVICE_JIRA_URL_DEV);
        return (this.urlBase == null ? urlToUse : super.getUrlBase());
    }

    public String createTicket(JiraClientConnector jiraClientConnector, String summaryMasterTicket, String summarySubTask, String description, Date dueDate) throws ServiceLocatorException, JiraException {
        String uidCreateur = JIRA_USER_PRODER;
        jiraClientConnector.resetAndLogin();

        //Ticket maitre
        IssueDetailsRemote detailsRemote = null;
        ProjectRemote project = jiraClientConnector.getProject();

        SearchRequestRemote searchRequest = new SearchRequestRemote();
        searchRequest.addParameter(new FreeTextParameterRemote("\"" + summaryMasterTicket + "\"", FreeTextParameterRemote.SUMMARY_FIELD));
        List<IssueRemote> issueRemotes = jiraClientConnector.searchIssue(searchRequest);
        for (IssueRemote issueRemote : issueRemotes) {
            if (issueRemote instanceof IssueDetailsRemote && issueRemote.getSummary().equals(summaryMasterTicket) && issueRemote.getParentId() == null) {
                detailsRemote = (IssueDetailsRemote) issueRemote;
                break;
            }
        }

        if (detailsRemote == null) {
            detailsRemote = new IssueDetailsRemote();
            detailsRemote.setSubTask(false);
            detailsRemote.setProjectId(project.getId());
            detailsRemote.setProjectKey(project.getKey());
            detailsRemote.setReporterName(uidCreateur);
            String assignee = (CoreUtils.isEnvProd() ? JIRA_USER_ASSIGNEE_PROD : JIRA_USER_ASSIGNEE_DEV);
            detailsRemote.setAssigneeName(assignee);
            detailsRemote.setSummary(summaryMasterTicket);
            IssueTypeRemote issueType = jiraClientConnector.getIssueType(JiraClientConnectorConstants.ISSUE_TYPE_TASK);
            detailsRemote.setIssueType(issueType);
            detailsRemote = jiraClientConnector.createIssue(detailsRemote);
        }
        Long parentId = detailsRemote.getId();

        //Sub task
        detailsRemote = new IssueDetailsRemote();
        detailsRemote.setProjectId(project.getId());
        detailsRemote.setProjectKey(project.getKey());
        detailsRemote.setDescription(description);
        detailsRemote.setReporterName(uidCreateur);
        String assignee = (CoreUtils.isEnvProd() ? JIRA_USER_ASSIGNEE_PROD : JIRA_USER_ASSIGNEE_DEV);
        detailsRemote.setAssigneeName(assignee);
        detailsRemote.setSummary(summarySubTask);
        IssueTypeRemote issueType = jiraClientConnector.getIssueType(JiraClientConnectorConstants.ISSUE_TYPE_SUBTASK);
        detailsRemote.setIssueType(issueType);
        detailsRemote.setSubTask(true);
        detailsRemote.setParentId(parentId);
        detailsRemote.setDueDate(new Timestamp(dueDate.getTime()));
        detailsRemote = jiraClientConnector.createIssue(detailsRemote);

        return detailsRemote.getKey();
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