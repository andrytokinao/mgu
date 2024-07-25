package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.BureauDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.*;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.springframework.ldap.core.LdapTemplate;

import javax.naming.Name;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by tvillard on 11/09/2015.
 */
public abstract class AbstractPage {

    protected Logger logger = Logger.getLogger(getClass());

    @Inject
    protected SecurityService securityService;

    @Inject
    protected ActionService actionService;

    @Inject
    protected DeclarationService declarationService;

    @Inject
    protected ClientZimbraService clientZimbraService;

    @Inject
    protected PeopleDao peopleDao;

    @Inject
    protected FormerPeopleDao formerPeopleDao;

    @Inject
    private LdapTemplate ldapTemplate;

    @Inject
    private BeanModelSource beanModelSource;

    @Inject
    private Messages messages;

    @Property
    private People people;

    @Inject
    protected SearchService searchService;

    @Inject
    protected ZoneDao zoneDao;

    @Inject
    protected BureauDao bureauDao;

    @Inject
    protected JobService jobService;

    @Inject
    protected JiraClientConnector jiraClientConnector;

    protected People currentUser;

    protected List<People> foundUsers;

    @Property
    protected String searchText;

    @Inject
    protected PaysDao paysDao;

    protected void executeAddActions(Object obj, Declaration declaration, Method methodBuildJsonData, Method methodGetPriority, Method methodgetParams, Actionstate actionstate) throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Action action = new Action();
        // String ref=....;
        // String message=....;
        JSONObject donnees = (JSONObject) methodBuildJsonData.invoke(obj, methodgetParams.invoke(obj), declaration.getDonnees());
        Integer prioriy = (Integer) methodGetPriority.invoke(obj);
        action.setPriorite(prioriy);
        action.setEtat(actionstate.toString());
        action.setType(obj.getClass().getName());
        action.setIdDeclaration(declaration.getId());
        action.setDonnees(donnees.toString());
        actionService.save(action);
    }

    protected Declaration createDeclaration(DeclarationDataBean declarationDataBean, String type) {
        Declaration declaration = new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        declaration.setDonnees(gson.toJson(declarationDataBean));
        declaration.setType(type);
        declarationService.save(declaration);
        logger.info("adding declaration with StandBy state -----> success ");

        return declaration;
    }

    public BeanModel<People> getPeopleModel() {

        BeanModel<People> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(People.class, messages);

        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.add(GestusrConstants.declarationDataBeanLogin, null);
        gridDataBeanForValidationModel.include("UID", "displayName", GestusrConstants.declarationDataBeanLogin, "email", GestusrConstants.action);
        return gridDataBeanForValidationModel;
    }

    public String getUserJob(People people) {
        Name name = peopleDao.buildFullDn(people.getUid());
        List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
        if (!jobsForUser.isEmpty()) {
            for (Jobs job : jobsForUser) {
                if (jobService.findByLdapId(job.getCn()) != null) {
                    logger.debug("Returning the first managed job for " + people.getUid() + ": " + job.getCn());
                    return job.getCn();
                }
            }
            return jobsForUser.get(0).getCn();
        }
        return null;
    }

    protected Boolean getStateUser(String uid) {
        People people = Utils.ldapGetPeopleByUid(peopleDao, uid);
        return people != null && people.isActive();
    }

    /*protected List<People> searchUser(String searchText) {
        ClientXmlRpcOptimail clientXmlRpcOptimail = new ClientXmlRpcOptimail();
        String mailLinkeo = clientXmlRpcOptimail.getIdUserByLogin(searchText, "mail");
        if (mailLinkeo != null) {
            searchText = mailLinkeo;
        }
        return searchUsers(searchText);
    }*/

    protected List<People> searchUsers(String searchText) {
        List<People> foundUsers = new ArrayList<>();
        if (searchText != null) {
            foundUsers = searchService.searchPeople(searchText);
        }
        return foundUsers;
    }

    public boolean isUserFound() {
        return currentUser != null && currentUser.isActive();
    }

    public boolean isUserNotFound() {
        return (searchText != null && currentUser == null && foundUsers != null && foundUsers.size() == 0) ||
                (currentUser != null && !currentUser.isActive());
    }

    public boolean isMultipleUsersFound() {
        return foundUsers != null && foundUsers.size() > 0;
    }

    public List<People> getFoundUsers() {
        return foundUsers;
    }

    public String getLogin(String mail) {
        if (StringUtils.isEmpty(mail))
            return "";
        return StringUtils.remove(mail, "@linkeo.com");
    }
}
