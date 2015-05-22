package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import org.apache.log4j.Logger;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;

import java.util.Date;

@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"})
public class AddDeclaration {
    private Logger logger = Logger.getLogger(getClass());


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
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();


        declaration.setDonnees(gson.toJson(declarationDataBean).toString());

        /*
         * fixme
         * instruction to be deleted after
         */

        declaration.setUidUser(generate(10));

        declarationService.addDeclaration(declaration);
        logger.info("adding declaration with StandBy state -----> success ");
        /*
         * todo
         * Create Jira Ticket
         * send émail to HR
         */
        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationService.updateDeclaration(declaration);
        logger.info("update  state of declaration from StandBy to A_valider -----> success ");
        return index;

    }



    /*
         * fixme
         * a methode to be deleted : used just or generate uid
         */

    public String generate(int length)
    {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890"; // Tu supprimes les lettres dont tu ne veux pas
        String pass = "";
        for(int x=0;x<length;x++)
        {
            int i = (int)Math.floor(Math.random() * 62); // Si tu supprimes des lettres tu diminues ce nb
            pass += chars.charAt(i);
        }
        System.out.println(pass);
        return pass;
    }
}

