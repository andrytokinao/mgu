package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.*;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;

import java.util.Date;

public class AddDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    @Inject
    private PeopleDao peopleDao;

    @Inject
    private ZoneDao zoneDao;

    @Inject
    private OrganisationDao organisationDao;

    @InjectPage
    private Index index;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private SecurityService securityService;

    // Other pages
    @Property
    @Persist(PersistenceConstants.FLASH)
    private Declaration declaration;

    @Property
    private Long idDeclaration;
    @Component(id = "addDeclarationFrom")
    private Form form;

    @Component
    private FormDeclaration formDeclaration;


    void onValidateFromAddDeclarationFrom() {

	        	 /*
                  * validation fields after clicked save
	              */


        if (!formDeclaration.validateFields()) {
            //  form.recordError(firstNameFild, "First Name is required.");
        }
            /*
             * todo validate other field
             */
    }


    @CommitAfter
    public Index onSuccess() {

        Declaration declaration = new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        Zone selectedZone = formDeclaration.getSelectedZone();
        declarationDataBean.setZone("" + selectedZone.getIdZone());
        declaration.setDonnees(gson.toJson(declarationDataBean).toString());
        declaration.setType(TypeDeclaration.CREATE.toString());
        declarationService.addDeclaration(declaration);
        logger.info("adding declaration with StandBy state -----> success ");

        //  Create Jira Ticket
        Utils utils = new Utils();
        utils.createTicket(declaration,selectedZone,organisationDao.findById(selectedZone.getOrgznisationId()));

        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationService.updateDeclaration(declaration);
        logger.info("update  state of declaration from StandBy to A_valider -----> success ");

        // send message to RH
        String sender;
        String receiver;
        if (CoreUtils.isEnvProd()) {
            sender = GestusrConstants.EMAIL_SUPPORT;
            receiver = GestusrConstants.EMAIL_RH;
        } else {
            sender = GestusrConstants.EMAIL_DEV;
            receiver = GestusrConstants.EMAIL_DEV;
        }
        String subject = GestusrConstants.MESSAGE_RH_SUBJECT_ARRIVEE;
        String message = utils.generateMassageBodyToRH();
        utils.sendEmail(sender, receiver, subject, message);
        return index;
    }
}

