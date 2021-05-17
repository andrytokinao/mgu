package com.linkeo.si.gestusr.pages;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Response;
import org.slf4j.Logger;

import java.io.IOException;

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

    private final static String LDAP_URLBASE = Config.getEnv("ldap.urlBase", "http://si-play1.linkeo.com:9000/");
    private final static String OPTIMAIL_URLBASE = Config.getEnv("ldap.urlBase", "http://optimail-lnk.linkeo.com/admin/_top");

    void setupRender() {
        if (currentUser != null) {
            editFlag = false;
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(currentUser);
        }
    }

    void onActivate(String check, String find) {
        Declaration declaration = null;
        String url = null;
        ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();

        if (check.equalsIgnoreCase("user")) {
            setLoad(false);
            currentUser = Utils.ldapGetPeopleByUid(peopleDao, find);
            if (currentUser == null) {
                declaration = declarationService.getDeclarationByUID(find);
            }
        }

        if (check.equalsIgnoreCase("uid")) {
            People people = Utils.ldapGetPeopleByUid(peopleDao, find);
            if (people != null)
                url = LDAP_URLBASE + "people?uid=" + people.getUid();
            else
                declaration = declarationService.getDeclarationByUID(find);
        }

        if (check.equalsIgnoreCase("login")) {
            String getLogin = rpcOptimail.getIdUserByLogin(find);
            if (getLogin != null) {
                url = OPTIMAIL_URLBASE + "?login=" + find;
            } else {
                declaration = declarationService.getDeclarationByLogin(find);
            }
        }

        if (check.equalsIgnoreCase("mail")) {
            find = find.concat("@linkeo.com");
            String getMail = rpcOptimail.getIdUserByEmail(find);

            if (getMail != null) {
                url = OPTIMAIL_URLBASE + "?adress=" + find;
            } else {
                declaration = declarationService.getDeclarationByMail(find);
            }
        }

        if (url != null) {
            try {
                response.sendRedirect(url);
            } catch (IOException ioe) {
                log.error("Error occurred", ioe);
            }
        } else if (declaration != null) {
            formDeclaration.setDonneesDeclaration(declaration.getDonnees());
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
