package com.linkeo.si.gestusr.pages;


/**
 * Created by wfarhat on 06/05/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.*;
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

import java.util.List;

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


    public boolean isAddDeclaration(Declaration declaration) {
        switch (TypeDeclaration.valueOf(declaration.getType())) {
            case CREATE:
                return true;
            case UPDATE:
            default:
                return false;
        }
    }

    public boolean isDepartDeclaration(Declaration declaration) {
        switch (TypeDeclaration.valueOf(declaration.getType())) {
            case UPDATE:
                Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                return (declarationDataBean.getDateLeavingLinkeo() != null);
            case CREATE:
            default:
                return false;
        }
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
