package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.CreateUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.gestusr.utils.tapestry.ZoneEncoder;
import com.linkeo.si.gestusr.utils.tapestry.ZoneModel;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class EditDeclaration {
    private Logger logger = Logger.getLogger(getClass());
    private static final String saveSubmitTypeAction="saveSubmitType";
	private static final String validateSubmitTypeAction="validateSubmitType";
    private static final String exitSubmitTypeAction="exitSubmitType";
	private String action;


    private List<Zone> zones;

    @Inject
    private ZoneDao zoneDao;

    @Property
    private Zone selectedZone;

    @Property
    @SessionState
    private boolean editFlag ;

    @InjectPage
    private Index index;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private ActionService actionService;

	@Property
	@Persist
	private DeclarationDataBean declarationDataBean;

    @SessionState
    @Property
    private Declaration declaration;
	
	 @Component(id = "firstNameFild")
     private TextField firstNameFild;

    @Component(id = "jobs")
    private Select jobs;

	 @Component(id = "saveSubmitType")
	 private Submit saveSubmitType;
	 
	 @Component(id = "validateSubmitType")
	 private Submit validateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;


    @Component(id = "editDeclarationsform")
    private Form form;
	 
	void setupRender() {
        logger.info("editFlag= "+editFlag);
        logger.info("Initialisation de la page editDeclaration");

        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        if(declaration!=null){
            logger.debug("declaration Id  wanted: " + declaration.getId());
            logger.debug("declaration date: "+declaration.getDonnees());
            declarationDataBean=gson.fromJson(declaration.getDonnees(),DeclarationDataBean.class);
        }

        zones=zoneDao.findAll();
        selectedZone=zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
    }
	 
	void onActivate() {

    }
		void onValidateFromEditDeclarationsform() {	
			
			 if(StringUtils.equals(action, saveSubmitTypeAction)){
	        	 /*
	        	  todo
	              * validation fields after clicked save 
	              */ 
	        	 
				 if (declarationDataBean.getFirstName()==null){

			            form.recordError(firstNameFild,"First Name is required.");
					}
				 
	         } else if(StringUtils.equals(action, validateSubmitTypeAction)){
	        	 /*
	        	   * todo
	              * validation of fields  after clicked validate 
	              */

                 if (declarationDataBean.getJob()==null){
                     form.recordError(jobs,"job is required");
                 }
             }
	    }
		

        @CommitAfter
		 void onSuccess(){
            Utils utils=new Utils();
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

            String jsonDecDataBean= gson.toJson(declarationDataBean);

	         if(StringUtils.equals(action, saveSubmitTypeAction)){
	        	 /*
	              * opérations after clicked save 
	              */

                 if(declaration!=null){
                     declaration.setDonnees(jsonDecDataBean);
                     declarationService.updateDeclaration(declaration);
                     logger.info("update of table delaration with id "+ declaration.getId()+ "------> Success");
                     utils.updateDescriptionOfTicket(declaration);
                 } else {
                     logger.info("update of table delaration with id "+ declaration.getId()+ "------> failed");
                 }

	        	 
	         } else if(StringUtils.equals(action, validateSubmitTypeAction)){

	        	 /*
	        	  * todo
	              * opérations after clicked validate
	              * 1: uppdate declaration table
	              */

                 if(declaration!=null){
                     /*
                      * fixme update only  donnees and state
                      */
                     declaration.setDonnees(jsonDecDataBean);
                     declaration.setState(DeclarationState.VALIDEE.toString());
                     declarationService.updateDeclaration(declaration);
                     logger.info("delaration with id "+ declaration.getId()+ " passed to "+DeclarationState.VALIDEE.toString());
                     logger.info("action : update of table delaration with id "+ declaration.getId()+ "------> Success");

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
                                 Method  methodgetParams = obj.getClass().getMethod("getParams");
                                 Method  methodBuildJsonData = obj.getClass().getMethod("buildJsonData",String[].class,String.class);
                                 Method  methodGetPriority = obj.getClass().getMethod("getPriority");
                                 executeAddActions(obj,declaration,methodBuildJsonData,methodGetPriority,methodgetParams);
                             } catch (InstantiationException  | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e ) {
                                 logger.error("Exception occurred", e);
                             }
                         }
                     }
                     declaration.setState(DeclarationState.EN_COURS.toString());
                     declarationService.updateDeclaration(declaration);
                     logger.info("delaration with id "+ declaration.getId()+ " passed to "+DeclarationState.EN_COURS.toString());

                     logger.debug("action : validate delaration with id "+ declaration.getId()+ "------> success");
             } else {
                 logger.info("action : validate delaration with id "+ declaration.getId()+ "------> failed");
             }
	         }
		}
		
		/*
		 * méthod to détect the button save clicked
		 */
		@OnEvent(component = "saveSubmitType", value = EventConstants.SELECTED)
		void saveSubmitTypeClicked() {
		    this.action = saveSubmitTypeAction;
		}
		
		/*
		 * méthod to détect the button validate clicked
		 */
		@OnEvent(component = "validateSubmitType", value = EventConstants.SELECTED)
		void validateSubmitTypeClicked() {
		    this.action = validateSubmitTypeAction;
		}

        /*
		 * méthod to détect the button validate clicked
		 */
        @OnEvent(component = "exitSubmitType", value = EventConstants.SELECTED)
        Index exitSubmitTypeClicked() {
            return  index;
        }

    /*
     * method to create actions
     */
    private void executeAddActions(Object obj,Declaration declaration,Method methodBuildJsonData,Method methodGetPriority,Method methodgetParams ) throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Action  action=new Action();
        // String ref=....;
        // String message=....;
        JSONObject deonnees= (JSONObject) methodBuildJsonData.invoke(obj,methodgetParams.invoke(obj),declaration.getDonnees().toString());
        Integer prioriy= (Integer) methodGetPriority.invoke(obj);
        action.setPriorite(prioriy);
        action.setEtat(Actionstate.TODO.toString());
        action.setType(obj.getClass().getName());
        action.setIdDeclaration(declaration.getId());
        action.setDonnees(deonnees.toString());
        actionService.addAction(action);
    }

    public List<String> getJobs() {
        List<String> jobs=new ArrayList<>();
        for(JobsList jobsList: JobsList.values()) {
            jobs.add(jobsList.getJob());
        }
        return jobs;
    }


    public SelectModel getZoneModel(){
        return (new ZoneModel(zones));
    }

    public ZoneEncoder getZoneEncoder() {
        return new ZoneEncoder(zoneDao);
    }
}
