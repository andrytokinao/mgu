package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.CreateUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.*;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;

/**
 * Created by wfarhat on 12/06/2015.
 */
@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"})
public class AffectDateDepart {
    private Logger logger = Logger.getLogger(getClass());

    @Inject
    private ActionService actionService;
    @Inject
    private ZoneDao zoneDao;

    @Inject
    private OrganisationDao organisationDao;


    @Property
    private Date dateDepart;

    @Inject
    private SecurityService securityService;

    @Inject
    private DeclarationService declarationService;

    @InjectPage
    private DeclarationDepart declarationDepart;

    @Property
    @SessionState
    private People people;

    @Inject
    private PeopleDao pdao;

    @Inject
    private ZoneDao zdao;

    @Property
    @SessionState
    private Zone zone;

    @Inject
    private CommercialDao commercialDao;

    @Property
    @SessionState
    private Commercial commercial;

    void setupRender() {

    }

    @CommitAfter
     public DeclarationDepart onSuccess() {

        //logger.debug("date depart= "+dateDepart);
        Declaration arrivalDeclaration=declarationService.findDeclarationByUid(people.getUid());
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");
        Declaration declaration=new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setType(TypeDeclaration.UPDATE.toString());
        declaration.setUidCreateur(securityService.getUserID());
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean =gson.fromJson(arrivalDeclaration.getDonnees(),DeclarationDataBean.class);
        declarationDataBean.setDateDepart(dateDepart);
        declaration.setDonnees(gson.toJson(declarationDataBean));
        declarationService.addDeclaration(declaration);
        logger.info("declaration of commercial depart saved with state"+declaration.getState());

        /*
         * création ticket
         */
        Utils utils=new Utils();

        Zone zone= zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
        if(zone!=null){
            Organisation organisation=organisationDao.findById(zone.getOrgznisationId());
            if(organisation!=null){
                String ticket= utils.createTicket(declaration, zone, organisation);
                if (ticket != null) {

                    declaration.setJiraTicket(ticket);
                    declarationService.updateDeclaration(declaration);
                }
            }
        }

        /*
         * send message to RH
         */
        String sender = GestusrConstants.EMAIL_SUPPORT;
        String receiver = GestusrConstants.EMAIL_RH;
        String subject=GestusrConstants.MESSAGE_RH_SUBJECT_DEPART;
        String message=utils.generateMessageDepart();
        utils.sendEmail(sender,receiver,subject,message);
        logger.debug("email envoy& à l'équipe RH");
        declaration.setState(DeclarationState.VALIDEE.toString());
        declarationService.updateDeclaration(declaration);
         /*
          * update Ticket
          */

        utils.updateDescriptionOfTicket(declaration);

        Reflections reflections=new Reflections(GestusrConstants.basePackageAction);
        Set<Class<? extends AbstractAction>> allClasses= reflections.getSubTypesOf(AbstractAction.class);
        for (Class<? extends AbstractAction> c : allClasses){
            Class[] theInterfaces = c.getInterfaces();
            if(new ArrayList(Arrays.asList(theInterfaces)).contains(CreateUserAction.class)){
                logger.debug("interface of the action  " + c.getName() + "  find");
                try {
                    Object obj = c.newInstance();
                    Method methodgetParams = obj.getClass().getMethod("getParams");
                    Method  methodBuildJsonData = obj.getClass().getMethod("buildJsonData",String[].class,String.class);
                    Method  methodGetPriority = obj.getClass().getMethod("getPriority");
                    executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, actionService, Actionstate.DELAYED.toString());
                } catch (InstantiationException  | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e ) {
                    logger.error("Exception occurred", e);
                }
            }
        }
        declaration.setState(DeclarationState.EN_COURS.toString());
        declarationService.updateDeclaration(declaration);
        logger.info("delaration with id "+ declaration.getId()+ " passed to "+DeclarationState.EN_COURS.toString());



        return declarationDepart;
    }
       /*
        * method to create actions
        */

    private  void executeAddActions(Object obj,Declaration declaration,Method methodBuildJsonData,Method methodGetPriority,Method methodgetParams, ActionService actionService , String state ) throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Action action=new Action();
        // String ref=....;
        // String message=....;
        JSONObject deonnees= (JSONObject) methodBuildJsonData.invoke(obj,methodgetParams.invoke(obj),declaration.getDonnees().toString());
        Integer prioriy= (Integer) methodGetPriority.invoke(obj);
        action.setPriorite(prioriy);
        action.setEtat(state);
        action.setType(obj.getClass().getName());
        action.setDeclaration(declaration);
        declaration.addAction(action);
        action.setDonnees(deonnees.toString());
        actionService.addAction(action);
    }

}

