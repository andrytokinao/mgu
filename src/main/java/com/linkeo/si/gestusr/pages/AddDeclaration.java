package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.gestusr.utils.tapestry.ZoneEncoder;
import com.linkeo.si.gestusr.utils.tapestry.ZoneModel;
import com.linkeo.si.jira.ws.services.beans.TicketUserCreationDataBean;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.beaneditor.Validate;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"})
public class AddDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    @Inject
    private PeopleDao peopleDao;

    private List<Zone> zones;

    @Inject
    private ZoneDao zoneDao;

    @Inject
    private OrganisationDao organisationDao;

    @Property
    private Zone selectedZone;

    @InjectPage
    private Index index;

    @Inject
    private DeclarationService declarationService;

    @Property
    @Persist
    private DeclarationDataBean declarationDataBean;

    @Inject
    private SecurityService securityService;


    // Other pages
    @Property
    @Persist(PersistenceConstants.FLASH)
    private Declaration declaration;


    @Component(id = "firstNameFild")
    @Validate("email")
    private TextField firstNameFild;

        /*
         * todo add other field to make validation
         */

    @Property
    private Long idDeclaration;
    @Component(id = "addDeclarationFrom")
    private Form form;

    void setupRender() {
        declarationDataBean = new DeclarationDataBean();
        zones=zoneDao.findAll();
    }

    void onValidateFromAddDeclarationFrom() {

	        	 /*
	              * validation fields after clicked save
	              */


        if (firstNameFild == null) {
            form.recordError(firstNameFild, "First Name is required.");
        }
            /*
             * todo validate other field
             */
    }

    @OnEvent(component="addDeclarationFrom")
    @CommitAfter
    public Index addDeclaration(){
        Utils utils=new Utils();
        SimpleDateFormat formater;
        Declaration declaration= new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        declarationDataBean.setZone(""+selectedZone.getIdZone());
        declaration.setDonnees(gson.toJson(declarationDataBean).toString());

        declarationService.addDeclaration(declaration);
        logger.info("adding declaration with StandBy state -----> success ");
        /*
         * todo
         * Create Jira Ticket
         * send émail to HR
         */


        TicketUserCreationDataBean ticketdata;

        String key="null";
        String description="";
        Organisation organisation;
        String summary="";
        if(selectedZone!=null){
             organisation =organisationDao.findById(selectedZone.getOrgznisationId());
             summary="Arrivée : commercial " + organisation.getNomOrganisation()+" - "+selectedZone.getNomZone()+" : "+declarationDataBean.getFirstName() +" "+declarationDataBean.getLastName();
         }


        description= utils.generateDescription(declaration,declarationDataBean);

        String u;
        JSONObject reslutExecuteService;
        String ticketKey;
        String res;
        try{
            ticketdata=new TicketUserCreationDataBean(key,description,summary,declaration.getUidCreateur());
            JSONObject data=JSONObject.fromObject(ticketdata);

            u= GestusrConstants.PREFIX_URL_CREATE_TICKET+""+ URLEncoder.encode(data.toString(), "UTF-8");
            logger.debug(u);
            URL url = new URL(u);
            URLConnection connection = (URLConnection)url.openConnection() ;
            InputStream i= connection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(i));
            StringBuffer s = new StringBuffer();
            String line;
            boolean testFind=false;
            while ((line = br.readLine()) != null) {
                reslutExecuteService= JSONObject.fromObject(line);
                res=reslutExecuteService.get("result").toString();
                ticketKey=reslutExecuteService.get("message").toString();
                if(StringUtils.equalsIgnoreCase(res, "true")){
                    logger.info("Ticket created with key "+ticketKey);
                    declaration.setJiraTicket(ticketKey);
                } else{
                    logger.error("Errror while creating Ticket");
                    logger.error(ticketKey);
                }
                logger.info("le resultat d'execusion de webservice est " + res);
            }

        } catch (Exception e){
            logger.error("Errror while calling the webservice of ticket creation");
            logger.error(e.getMessage());
            e.printStackTrace();
        }

        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationService.updateDeclaration(declaration);
        logger.info("update  state of declaration from StandBy to A_valider -----> success ");
        /*
         * send message to RH
         */
        String sender = GestusrConstants.EMAIL_SUPPORT;
        String receiver = GestusrConstants.MESSAGE_RH_ADDRESS;
        String subject=GestusrConstants.MESSAGE_RH_SUBJECT;
        String message=utils.generateMassageBodyToRH();
        utils.sendEmail(sender,receiver,subject,message);
        return index;

    }

    public SelectModel getZoneModel(){
        return (new ZoneModel(zones));
    }


    public ZoneEncoder getZoneEncoder() {
        return new ZoneEncoder(zoneDao);
    }
}

