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
import net.sf.json.JSONObject;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.apache.tapestry5.services.Response;
import org.slf4j.Logger;

import java.io.IOException;
import java.util.List;

/**
 * Start page of application testTapestry.
 */

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class Index {

    enum DeclarationTab {
        TO_VALIDATE, IN_PROGRESS, TRAITED;
    }

    @Property
    private String urlTicket;

    @Inject
    private PeopleDao pdao;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private SecurityService securityService;

    @Inject
    private Logger logger;

    @Persist(PersistenceConstants.FLASH)
    private DeclarationTab selectedTab;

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

	 /*
      * construire un modèle pour la liste des GridDataBeans traitées
	  */

    void setupRender() {
        Declaration d = new Declaration();
        if (CoreUtils.isEnvProd()) {
            urlTicket = GestusrConstants.URl_BASE_TICKET_PROD;
        } else {
            urlTicket = GestusrConstants.URl_BASE_TICKET_DEV;
        }
    }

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
        return urlTicket + key;
    }

    public boolean isUserValidate() {
        return securityService.isUserInRole("ROLE_CAN_VALIDATE");
    }

    public boolean isUserUpdate() {
        return securityService.isUserInRole("ROLE_CAN_UPDATE");
    }

    public String getTabPaneforTab1() {

        if (selectedTab != null && selectedTab.equals(DeclarationTab.TO_VALIDATE)) {
            return "tab-pane active";
        } else if (selectedTab == null
                && securityService.isUserInRole("ROLE_CAN_VALIDATE")) {
            return "tab-pane active";
        } else {
            return "tab-pane";
        }
    }

    public String getTabPaneforTab2() {

        if (selectedTab != null && selectedTab.equals(DeclarationTab.IN_PROGRESS)) {
            return "tab-pane active";
        } else if (selectedTab == null
                && !securityService.isUserInRole("ROLE_CAN_VALIDATE")) {
            return "tab-pane active";
        } else {
            return "tab-pane";
        }
    }

    public String getTabPaneforTab3() {

        if (selectedTab != null && selectedTab.equals(DeclarationTab.TRAITED)) {
            return "tab-pane active";
        } else {
            return "tab-pane";
        }
    }

    public String getToValidateTabActive() {

        if ((selectedTab != null && selectedTab.equals(DeclarationTab.TO_VALIDATE))
                || (selectedTab == null && isUserValidate())) {
            return "active";
        }
        return "";
    }

    public String getInProgressTabActive() {
        if ((selectedTab != null && selectedTab.equals(DeclarationTab.IN_PROGRESS))
                || (selectedTab == null && !isUserValidate())) {
            return "active";
        }
        return "";
    }

    public String getTraitedTabActive() {
        if (selectedTab != null && selectedTab.equals(DeclarationTab.TRAITED)) {
            return "active";
        }
        return "";
    }

    public void onActivate(DeclarationTab declarationTab) {
        this.selectedTab = declarationTab;
    }

    public DeclarationTab onPassivate() {
        return this.selectedTab;
    }

    void onActionFromToValidateTab() {
        selectedTab = DeclarationTab.TO_VALIDATE;
        try {
            response.sendRedirect("#toValidateTabContent");
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    void onActionFromInProgressTab() {
        selectedTab = DeclarationTab.IN_PROGRESS;
        try {
            response.sendRedirect("#inProgressTabContent");
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }

    void onActionFromTraitedTab() {
        selectedTab = DeclarationTab.TRAITED;
        try {
            response.sendRedirect("#traitedTabContent");
        } catch (IOException e) {
            logger.error(e.getMessage());
        }
    }
}
