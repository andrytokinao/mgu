package com.linkeo.si.gestusr.pages;


/**
 * Created by wfarhat on 06/05/2015.
 */

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import com.linkeo.si.jiraClientConnector.JiraClientConnectorConstants;
import com.linkeo.si.jiraClientConnector.exception.AuthenticationException;
import com.linkeo.si.jiraClientConnector.exception.JiraException;
import com.reserveamerica.commons.ServiceLocatorException;
import com.reserveamerica.jirarmi.beans.issue.CustomFieldRemote;
import com.reserveamerica.jirarmi.beans.issue.IssueDetailsRemote;
import com.reserveamerica.jirarmi.beans.issue.IssueRemote;
import com.reserveamerica.jirarmi.beans.issue.IssueTypeRemote;
import com.reserveamerica.jirarmi.beans.issue.link.IssueLinkRemote;
import com.reserveamerica.jirarmi.beans.project.ProjectRemote;
import com.reserveamerica.jirarmi.beans.search.FreeTextParameterRemote;
import com.reserveamerica.jirarmi.beans.search.SearchRequestRemote;
import net.sf.json.JSONObject;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.apache.tapestry5.services.Response;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Start page of application testTapestry.
 */

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class Index {

    @Inject
    private PeopleDao pdao;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private SecurityService securityService;

    @Inject
    private Logger logger;

    @Property
    private Declaration declaration;

    @Property
    private boolean editFlag;

    @Inject
    private Response response;

    public Index() {
    }

    @Inject
    private BeanModelSource beanModelSource;

    @Inject
    private Messages messages;

    @InjectPage
    private EditDeclaration editDeclaration;

    public BeanModel<Declaration> getDeclarationTraitedModel() {

        if (isUserUpdate()) {
            return getDeclarationModelForUpdate();
        } else {
            return getDeclarationModel();
        }
    }

    public List<Declaration> getListTraitedDeclarations() {
        List<Declaration> declarations;
        if (securityService.isUserInRole("ROLE_CAN_VALIDATE")) {
            declarations = declarationService.getDeclarationsOfLastMonth(TypeDeclaration.CREATE, DeclarationState.TRAITEE);
            declarations.addAll(declarationService.getDeclarationsOfLastMonth(TypeDeclaration.UPDATE, DeclarationState.TRAITEE));
        } else {
            declarations = declarationService.getDeclarationsOfLastMonth(TypeDeclaration.CREATE, DeclarationState.TRAITEE,
                    securityService.getUserID());
        }
        return declarations;
    }

    public BeanModel<Declaration> getDeclarationInProgressdModel() {
        if (isUserUpdate()) {
            return getDeclarationModelForUpdate();
        } else {
            return getDeclarationModel();
        }
    }

    public List<Declaration> getListDeclarationsInProgress() {

        List<Declaration> declarations;
        if (securityService.isUserInRole("ROLE_CAN_VALIDATE")) {
            declarations = declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.EN_COURS);
            declarations.addAll(declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS,
                    securityService.getUserID(), null));
        } else {
            declarations = declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.EN_COURS,
                    securityService.getUserID(), null);
            declarations.addAll(declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.A_VALIDER,
                    securityService.getUserID(), null));
        }
        return declarations;
    }


    public BeanModel<Declaration> getDeclarationForValidationModel() {
        return getDeclarationModel();
    }


    public List<Declaration> getListDeclarationForValidation() {
        return declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.A_VALIDER);
    }

    private BeanModel<Declaration> getDeclarationModel() {

        BeanModel<Declaration> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanForValidationModel.add(GestusrConstants.creatorFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.include(GestusrConstants.declarationUidCreateur, GestusrConstants.creatorFisrAndLastName,
                GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation, GestusrConstants.action);
        return gridDataBeanForValidationModel;
    }

    private BeanModel<Declaration> getDeclarationModelForUpdate() {

        BeanModel<Declaration> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanForValidationModel.add(GestusrConstants.creatorFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.include(GestusrConstants.declarationUidCreateur, GestusrConstants.creatorFisrAndLastName,
                GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation,
                GestusrConstants.declarationJiraTicket, GestusrConstants.declarationType, GestusrConstants.action);
        return gridDataBeanForValidationModel;
    }

    public String getTypeDeclaration(Declaration declaration) {
        return declaration.getType();
    }

    public String getFirstAndLastNameOfCrator(String uid) {
        People p = null;
        try {
            p = pdao.findByUid(uid);
        } catch (Exception e) {
            logger.info("Error when extraction uid");
        }
        String ret = "";
        if (p != null) {
            ret = p.getFirstName() != null ? (p.getFirstName() + " ") : "";
            ret = p.getLastName() != null ? ret + p.getLastName() : ret;
        }
        return ret;
    }

    /*
     * extract firstName and llastName of user created or to crate
     */
    public String getFirstAndLastNameOfUser(String donnees) {
        JSONObject jsonObject = JSONObject.fromObject(donnees);
        String ret = "";
        if (jsonObject != null) {
            ret = jsonObject.get(String.valueOf(GestusrConstants.declarationDataBeanfirstName)) + " " + jsonObject.get(String.valueOf(GestusrConstants.declarationDataBeanLastName));
        }
        return ret;
    }

    public String getUrlTicket(String key) {
        String urlTicket;
        if (CoreUtils.isEnvProd()) {
            urlTicket = GestusrConstants.URl_BASE_TICKET_PROD;
        } else {
            urlTicket = GestusrConstants.URl_BASE_TICKET_DEV;
        }
        return urlTicket + key;
    }

    public boolean isUserValidate() {
        return securityService.isUserInRole("ROLE_CAN_VALIDATE");
    }

    public boolean isUserUpdate() {
        return securityService.isUserInRole("ROLE_CAN_UPDATE");
    }

    public String getTabPaneforTab2() {

        boolean canValidate = securityService.isUserInRole("ROLE_CAN_VALIDATE");
        if (canValidate) {
            return "tab-pane";
        } else {
            return "tab-pane active";
        }
    }

    Object onActionFromViewInProgressDeclaration(long id) {
        return viewDeclaration(id, false);
    }

    Object onActionFromViewTraitedDeclaration(long id) {
        return viewDeclaration(id, false);
    }

    Object onActionFromEditToValidateDeclaration(long id) {
        return viewDeclaration(id, true);
    }

    private Object viewDeclaration(long id, boolean canEdit) {
        editDeclaration.setIdDeclaration(id);
        editDeclaration.setEditFlag(canEdit);
        return editDeclaration;
    }


}
