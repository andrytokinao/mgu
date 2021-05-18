package com.linkeo.si.gestusr.pages;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Response;
import org.slf4j.Logger;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class DisplayUser extends AbstractPage {

    @Component
    private FormDeclaration formDeclaration;

    @Component(id = "showDeclarationsform")
    private Form form;

    @SessionState
    private Boolean editFlag;
    private boolean editFlagExists;

    @Inject
    private Response response;

    @Inject
    private Logger log;

    @Persist
    private boolean load;

    void setupRender() {
        if (currentUser != null) {
            editFlag = false;
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(currentUser);
        }
    }

    void onActivate(String value) {
        if (!value.isEmpty()) {
            log.info("display user => value " + value);
            Declaration declaration = declarationService.getDeclaration(value);
            if (declaration != null) {
                log.info("#Declaration" + declaration.getId() + "found");
                formDeclaration.setDonneesDeclaration(declaration.getDonnees());
            }
        }
    }

    public boolean isLoad() {
        return load;
    }

    public void setLoad(boolean load) {
        this.load = load;
    }

    @CleanupRender
    void cleanupRender() {
        setLoad(true);
    }
}
