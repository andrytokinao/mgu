package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.linkeo.si.gestusr.actions.JiraUtilisateurCreation;
import com.linkeo.si.gestusr.entities.Action;
import com.linkeo.si.gestusr.entities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;

import com.linkeo.si.gestusr.utils.DeclarationState;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;


import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;


@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"},library = {"context:mybootstrap/js/bootstrap.js"})
public class EditDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    private String [] listCreateUserClasses={"com.linkeo.si.gestusr.actions.JiraUtilisateurCreation",
                                             "com.linkeo.si.gestusr.actions.LdapJobAssociation",
                                             "com.linkeo.si.gestusr.actions.LdapPeopleCreation",
                                             "com.linkeo.si.gestusr.actions.MailBoxCreation",
                                             "com.linkeo.si.gestusr.actions.MailFinTraitementEnvoi",
                                             "com.linkeo.si.gestusr.actions.SiapcCrmUtilisateurCreation",
                                             "com.linkeo.si.gestusr.actions.SiapCommercialCreation"};


    private static final String saveSubmitTypeAction="saveSubmitType";
	private static final String validateSubmitTypeAction="validateSubmitType";
    private static final String exitSubmitTypeAction="exitSubmitType";
	private String action;

    @InjectPage
    private Index index;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private ActionService actionService;

	@Property
	@Persist
	private DeclarationDataBean declarationDataBean;

    @Persist
    @Property
    private Declaration declaration;
	
	 @Component(id = "firstNameFild")
	    private TextField firstNameFild;
	 
	 @Component(id = "saveSubmitType")
	 private Submit saveSubmitType;
	 
	 @Component(id = "validateSubmitType")
	 private Submit validateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;

	@Property
	private Long idDeclaration;

	 @Component(id = "editDeclarationsform")
	 private Form form;
	 
	 void setupRender() {
        logger.info("Initialisation de la page editDeclaration");
	}
	 
	void onActivate(Long idDeclaration) {
        this.idDeclaration = idDeclaration;
        declaration= declarationService.findDeclarationById(idDeclaration);
        Gson gs=new Gson();
        if(declaration!=null){
            declarationDataBean=gs.fromJson(declaration.getDonnees(),DeclarationDataBean.class);
        }
    }
		void onValidateFromEditDeclarationsform() {	
			
			 if(StringUtils.equals(action, saveSubmitTypeAction)){
	        	 /*
	              * validation fields after clicked save 
	              */ 
	        	 
				 if (declarationDataBean.getFirstName()==null){

			            form.recordError(firstNameFild,"First Name is required.");
					}
				 
	         } else if(StringUtils.equals(action, validateSubmitTypeAction)){
	        	 /*
	              * validation of fields  after clicked validate 
	              */

	         }
	    }
		
		@OnEvent(component="editDeclarationsform")
        @CommitAfter
		public void saveAfterSubmit(){
            JSONObject jsonDecDataBean= JSONObject.fromObject(declarationDataBean);

	         if(StringUtils.equals(action, saveSubmitTypeAction)){
	        	 /*
	              * opérations after clicked save 
	              */

                 if(declaration!=null){
                     declaration.setDonnees(jsonDecDataBean.toString());
                     declarationService.updateDeclaration(declaration);
                     logger.info("update of table delaration with id "+ declaration.getId()+ "------> Success");
                 } else {
                     logger.info("update of table delaration with id "+ declaration.getId()+ "------> failed");
                 }

	        	 
	         } else if(StringUtils.equals(action, validateSubmitTypeAction)){

	        	 /*
	              * opérations after clicked validate
	              * 1: uppdate declaration table
	              */

                 if(declaration!=null){
                     /*
                      * fixme update only  donnees and state
                      */
                     declaration.setDonnees(jsonDecDataBean.toString());
                     declaration.setState(DeclarationState.VALIDEE.toString());
                     declarationService.updateDeclaration(declaration);
                     logger.info("action : update of table delaration with id "+ declaration.getId()+ "------> Success");

                     /*
                      *  todo modier ticket jira
                      */

                     for(String actionCration:listCreateUserClasses){
                         Class c = null;
                         try {
                             c = Class.forName(actionCration);
                             Object obj = c.newInstance();
                             Method  methodBuildJsonData = obj.getClass().getMethod("buildJsonData",String[].class,String.class);
                             Method  methodGetPriority = obj.getClass().getMethod("getPriority");
                             Field field = c.getField("params");

                             executeAddActions(obj,declaration,methodBuildJsonData,methodGetPriority);
                         } catch (ClassNotFoundException | InstantiationException  | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e ) {
                             e.printStackTrace();
                         }
                     }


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
    private void executeAddActions(Object obj,Declaration declaration,Method methodBuildJsonData,Method methodGetPriority ) throws InvocationTargetException, IllegalAccessException {
        Action  action=new Action();
        // String ref=....;
        // String message=....;
        JSONObject deonnees= (JSONObject) methodBuildJsonData.invoke(obj,JiraUtilisateurCreation.params,declaration.getDonnees().toString());
        Integer prioriy= (Integer) methodGetPriority.invoke(obj);
        action.setPriorite(prioriy);
        action.setEtat(Actionstate.TODO.toString());
        action.setType(obj.getClass().getName());
        action.setIdDeclaration(declaration.getId());
        action.setDonnees(deonnees.toString());
        actionService.addAction(action);
    }

    private Object[] transforFieldToTabOfString(Field field,Object obj) throws IllegalAccessException{
        List<String> ret= new ArrayList<>();
        Object[] object = (Object[]) field.get(obj);
        for (int j = 0; j < object.length; j++) {
           ret.add(object[j].toString());
        }
       return ret.toArray();
    }

}
