package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.*;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;

public class AddDeclaration extends AbstractPage {

    @Property
    private Declaration declaration;

    @Property
    private Long idDeclaration;

    @Component(id = "addDeclarationFrom")
    private Form form;

    @Component
    private FormDeclaration formDeclaration;

    @SessionState
    private boolean editFlag;

    void setupRender() {
        editFlag = true;
    }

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
        formDeclaration.validateForm(form);
    }


    @CommitAfter
    public String onSuccess() {

        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();

        declarationDataBean.setJob("" + formDeclaration.getJob().getLabel());
        Declaration declaration = createDeclaration(declarationDataBean, TypeDeclaration.CREATE.toString());

        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationService.updateDeclaration(declaration);
        logger.info("update  state of declaration from StandBy to A_valider -----> success ");

        return "Index";
    }
}

