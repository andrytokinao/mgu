package com.linkeo.si.gestusr.pages;

/**
 * Created by wfarhat on 07/05/2015.
 */

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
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
    private Boolean editFlag;
    private boolean editFlagExists;

    void setupRender() {
        editFlag = true;
        //TODO Code Specifique Commercial : prévoir d'afficher un formulaire spécifique au job du futur user. Pré étape de sélection du job à prévoir
    }

    void onValidateFromAddDeclarationFrom() {
        formDeclaration.validateForm(form);
    }

    @CommitAfter
    public String onSuccess() {
        String password="";
        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        declarationDataBean.setJob("" + formDeclaration.getJob().getJobName());
        while(password.length()<10){
            password = Utils.encrypt(Utils.generatePassword());
        }
        declarationDataBean.setPassword(password);
        Declaration declaration = createDeclaration(declarationDataBean, TypeDeclaration.CREATE.toString());
        declaration.setState(DeclarationState.A_VALIDER.toString());
        declarationService.update(declaration);
        logger.info("update state of declaration from StandBy to A_valider -----> success ");
        return "Index";
    }
}

