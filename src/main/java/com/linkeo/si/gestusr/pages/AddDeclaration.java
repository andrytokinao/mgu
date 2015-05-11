package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.linkeo.si.gestusr.entities.Declaration;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import net.sf.json.JSONObject;
import org.apache.log4j.Logger;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;

import java.util.Date;

@Import(stylesheet = { "context:css/js.css"})
public class AddDeclaration {
    private Logger logger = Logger.getLogger(getClass());


    @Property
    @Persist
    private DeclarationDataBean declarationDataBean;

    @Inject
    private SecurityService securityService;

    @Inject
    private Session session;
    // Other pages
    @Property
    @Persist(PersistenceConstants.FLASH)
    private Declaration declaration;


    @Component(id = "firstNameFild")
    private TextField firstNameFild;
        /*
         * to do add other field to make validation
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
             * to do validate other field
             */
    }

    @OnEvent(component="addDeclarationFrom")
    @CommitAfter
    public void addDeclaration(){
        Declaration declaration= new Declaration();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur(securityService.getUserID());
        JSONObject jsonDecDataBean= JSONObject.fromObject(declarationDataBean);
        declaration.setDonnees(jsonDecDataBean.toString());
        session.save(declaration);
        logger.info("adding declaration -----> success ");
    }
}

