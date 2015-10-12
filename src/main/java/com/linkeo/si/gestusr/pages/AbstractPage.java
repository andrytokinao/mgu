package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.ioc.annotations.Inject;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;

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

    protected void executeAddActions(Object obj, Declaration declaration, Method methodBuildJsonData, Method methodGetPriority, Method methodgetParams, Actionstate actionstate) throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Action action = new Action();
        // String ref=....;
        // String message=....;
        JSONObject deonnees = (JSONObject) methodBuildJsonData.invoke(obj, methodgetParams.invoke(obj), declaration.getDonnees().toString());
        Integer prioriy = (Integer) methodGetPriority.invoke(obj);
        action.setPriorite(prioriy);
        action.setEtat(actionstate.toString());
        action.setType(obj.getClass().getName());
        action.setDeclaration(declaration);
        declaration.addAction(action);
        action.setDonnees(deonnees.toString());
        actionService.addAction(action);
    }

    protected Declaration createDeclaration(DeclarationDataBean declarationDataBean, String type) {
        Declaration declaration = new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        declaration.setDonnees(gson.toJson(declarationDataBean).toString());
        declaration.setType(type);
        declarationService.clear();
        declarationService.addDeclaration(declaration);
        logger.info("adding declaration with StandBy state -----> success ");

        return declaration;
    }
}
