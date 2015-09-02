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
import com.linkeo.si.jira.ws.services.beans.TicketUserCreationDataBean;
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

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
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
        Utils utils = new Utils();
        Declaration declaration = new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        Zone selectedZone =  formDeclaration.getSelectedZone();
        declarationDataBean.setZone("" + selectedZone.getIdZone());
        declaration.setDonnees(gson.toJson(declarationDataBean).toString());
        declaration.setType(TypeDeclaration.CREATE.toString());
        declarationService.addDeclaration(declaration);
        logger.info("adding declaration with StandBy state -----> success ");

        //  Create Jira Ticket

        TicketUserCreationDataBean ticketdata;

        String key = "null";
        String description = "";
        Organisation organisation;
        String summary = "";
        if (selectedZone != null) {
            organisation = organisationDao.findById(selectedZone.getOrgznisationId());
            summary = "Arrivée : commercial " + organisation.getNomOrganisation() + " - " + selectedZone.getNomZone() + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
        }

        description = utils.comingDescriptionTicket(declaration);

        String u;
        JSONObject reslutExecuteService;
        String ticketKey;
        String res;
        try {
            ticketdata = new TicketUserCreationDataBean(key, description, summary, declaration.getUidCreateur());
            JSONObject data = JSONObject.fromObject(ticketdata);

            u = GestusrConstants.PREFIX_URL_CREATE_TICKET + "" + URLEncoder.encode(data.toString(), "UTF-8");
            logger.debug(u);
            URL url = new URL(u);
            URLConnection connection = (URLConnection) url.openConnection();
            InputStream i = connection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(i));
            StringBuffer s = new StringBuffer();
            String line;
            boolean testFind = false;
            while ((line = br.readLine()) != null) {
                reslutExecuteService = JSONObject.fromObject(line);
                res = reslutExecuteService.get("result").toString();
                ticketKey = reslutExecuteService.get("message").toString();
                if (StringUtils.equalsIgnoreCase(res, "true")) {
                    logger.info("Ticket created with key " + ticketKey);
                    declaration.setJiraTicket(ticketKey);
                } else {
                    logger.error("Errror while creating Ticket " + ticketKey);
                }
                logger.info("le resultat d'execution de webservice est " + res);
            }

        } catch (Exception e) {
            logger.error("Errror while calling the webservice of ticket creation", e);
        }

        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationService.updateDeclaration(declaration);
        logger.info("update  state of declaration from StandBy to A_valider -----> success ");

        // send message to RH
        String sender = GestusrConstants.EMAIL_SUPPORT;
        String receiver = GestusrConstants.EMAIL_RH;
        String subject = GestusrConstants.MESSAGE_RH_SUBJECT_ARRIVEE;
        String message = utils.generateMassageBodyToRH();
        utils.sendEmail(sender, receiver, subject, message);
        return index;
    }
}

