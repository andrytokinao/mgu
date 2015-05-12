package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.linkeo.si.gestusr.entities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationServices;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;

import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;


import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;


@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"},library = {"context:mybootstrap/js/bootstrap.js"})
public class EditDeclaration {

	private static final String saveSubmitTypeAction="saveSubmitType";
	private static final String validateSubmitTypeAction="validateSubmitType";

	private String action;

    @Inject
    private DeclarationServices declarationServices;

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
	 
	@Property
	private Long idDeclaration;

	 @Component(id = "editDeclarationsform")
	 private Form form;
	 
	 void setupRender() {
	}
	 
	void onActivate(Long idDeclaration) {
        this.idDeclaration = idDeclaration;
        declaration=declarationServices.findDeclarationById(idDeclaration);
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
		public void editer(){
         
	         if(StringUtils.equals(action, saveSubmitTypeAction)){
	        	 /*
	              * opérations after clicked save 
	              */

                 JSONObject jsonDecDataBean= JSONObject.fromObject(declarationDataBean);
                 declaration.setDonnees(jsonDecDataBean.toString());
                 declarationServices.updateDeclaration(declaration);
	        	 
	         } else if(StringUtils.equals(action, validateSubmitTypeAction)){

	        	 /*
	              * opérations after clicked validate 
	              */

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
		
		
}
