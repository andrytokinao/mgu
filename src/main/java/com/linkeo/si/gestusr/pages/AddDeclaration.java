package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.linkeo.si.gestusr.entities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationServices;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.internal.structure.Page;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;

import java.util.Date;

@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"},library = {"context:mybootstrap/js/bootstrap.js"})
public class AddDeclaration {
    private Logger logger = Logger.getLogger(getClass());


    @InjectPage
    private Index index;

    @Inject
    private DeclarationServices declarationServices;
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
        Declaration declaration= new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        JSONObject jsonDecDataBean= JSONObject.fromObject(declarationDataBean);
        declaration.setDonnees(jsonDecDataBean.toString());
        declarationServices.addDeclaration(declaration);
        logger.info("adding declaration with StandBy state -----> success ");
        /*
         * todo
         * Create Jira Ticket
         * send émail to HR
         */
        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationServices.updateDeclaration(declaration);
        logger.info("update  state of declaration from StandBy to A_valider -----> success ");
        return index;

    }
}

