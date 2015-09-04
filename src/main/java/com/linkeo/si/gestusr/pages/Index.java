package com.linkeo.si.gestusr.pages;


/**
 * Created by wfarhat on 06/05/2015.
 */

import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.BeanModelSource;
import org.apache.tapestry5.services.ajax.AjaxResponseRenderer;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.slf4j.Logger;

import java.util.List;

/**
 * Start page of application testTapestry.
 */

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class Index {

    @Property
    private String urlTicket;

    @Inject
    private PeopleDao pdao;

    @Inject
    private JobsDao jdao;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private JavaScriptSupport javaScriptSupport;


    @Property
    @SessionState
    private Declaration declaration;

    @Inject
    private SecurityService securityService;

    @Inject
    private Logger logger;

    @Inject
    private AjaxResponseRenderer ajaxResponseRenderer;

    @Property
    @Inject
    @Symbol(SymbolConstants.TAPESTRY_VERSION)
    private String tapestryVersion;

    @InjectPage
    private EditDeclaration editDeclaration;
    @SessionState
    private boolean editFlag;


    public Index() {
    }


    void afterRender() {
        //javaScriptSupport.require("bootstrap/tab");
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
        BeanModel<Declaration> gridDataBeanTraitedModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanTraitedModel.add(GestusrConstants.creatorFisrAndLastName, null);
        gridDataBeanTraitedModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanTraitedModel.add(GestusrConstants.action, null);
        gridDataBeanTraitedModel.include(GestusrConstants.declarationUidCreateur, GestusrConstants.creatorFisrAndLastName, GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation, GestusrConstants.declarationDateTraitement, GestusrConstants.declarationJiraTicket, GestusrConstants.action);
        return gridDataBeanTraitedModel;
    }

    public List<Declaration> getListtraitedDeclarations() {

        List<Declaration> declarations = declarationService.getTraitedDeclarationsCreateOfLastMonth();
        return declarations;
    }

    public BeanModel<Declaration> getDeclarationInProgressdModel() {
        BeanModel<Declaration> gridDataBeanInProgressdModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanInProgressdModel.add(GestusrConstants.creatorFisrAndLastName, null);
        gridDataBeanInProgressdModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanInProgressdModel.add(GestusrConstants.action, null);
        gridDataBeanInProgressdModel.include(GestusrConstants.declarationUidCreateur, GestusrConstants.creatorFisrAndLastName, GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation, GestusrConstants.declarationJiraTicket, GestusrConstants.action);
        return gridDataBeanInProgressdModel;
    }


    public List<Declaration> getListDeclarationsraitementInProgress() {

        List<Declaration> declarations = declarationService.getInProgressDeclarationsCreate();
        return declarations;
    }


    public BeanModel<Declaration> getDeclarationForValidationModel() {

        BeanModel<Declaration> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanForValidationModel.add(GestusrConstants.creatorFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.include(GestusrConstants.declarationUidCreateur, GestusrConstants.creatorFisrAndLastName, GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation, GestusrConstants.declarationJiraTicket, GestusrConstants.action);
        return gridDataBeanForValidationModel;
    }


    public List<Declaration> getListDeclarationForValidation() {
        List<Declaration> declarations = declarationService.getReadyForValidationDeclarationsCreate();
        return declarations;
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
            ret = p.getFirstName() != null ? p.getFirstName() : "" + " " + p.getLastName() != null ? p.getLastName() : "";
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


    EditDeclaration onActionFromEditDeclaration(long idDeclaration) {
        editFlag = true;
        declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        return editDeclaration;

    }

    EditDeclaration onActionFromDisplayTraitedDeclaration(long idDeclaration) {
        editFlag = false;
        declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        return editDeclaration;
    }

    EditDeclaration onActionFromDisplayInProgressDeclaration(long idDeclaration) {
        editFlag = false;
        declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        return editDeclaration;
    }

    public String getUrlTicket(String key) {
        return urlTicket + key;
    }

}
