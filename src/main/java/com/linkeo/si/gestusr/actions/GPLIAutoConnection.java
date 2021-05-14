package com.linkeo.si.gestusr.actions;

import com.gargoylesoftware.htmlunit.BrowserVersion;
import com.gargoylesoftware.htmlunit.FailingHttpStatusCodeException;
import com.gargoylesoftware.htmlunit.SilentCssErrorHandler;
import com.gargoylesoftware.htmlunit.WebClient;
import com.gargoylesoftware.htmlunit.html.HtmlElement;
import com.gargoylesoftware.htmlunit.html.HtmlForm;
import com.gargoylesoftware.htmlunit.html.HtmlPage;
import com.gargoylesoftware.htmlunit.html.HtmlSubmitInput;
import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.net.MalformedURLException;

/**
 * Created by tvillard on 12/10/2015.
 */
@Repository
public class GPLIAutoConnection extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private static final String NEW_CAS_TITLE = "Portail SI";
    private static final String CAS_TITLE = "Groupe Linkeo";
    private static final String ALT_CAS_TITLE = "IT - Groupe Linkeo";
    private static final String OLD_CAS_TITLE = "CAS – Central Authentication Service";

    private static final String GLPI_LOGIN_URL = Config.getEnv("glpi.urlBase", "https://lnkas.com/lnkas/login?service=http%3A%2F%2Focsinventory-ng.linkeo.com%2Fglpi%2Flogin.php");

    private final int priority = 40;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    private String[] params = {GestusrConstants.declarationDataBeanPassword};

    public String[] getParams() {
        return params;
    }

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {
        result = false;
        if (CoreUtils.isEnvProd()) {
            //Ne fonctionne que si on est en Prod
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            if (declaration != null) {
                if (!Utils.isUidExistsInLDAP(peopleDao, declaration.getUidUser())) {
                    message = "Error while executing  GPLIAutoConnection : uid "  + declaration.getUidUser() + " not found in LDAP";
                    log.error(getLogMessage());
                    return;
                }
                WebClient webClient = initWebClient();
                try {
                    if (webClient.getCookieManager() != null) {
                        webClient.getCookieManager().clearCookies();
                    }
                    HtmlPage page = webClient.getPage(GLPI_LOGIN_URL);
                    if (page == null) {
                        throw new IOException();
                    }
                    if (StringUtils.equals(NEW_CAS_TITLE, page.getTitleText()) || StringUtils.equals(CAS_TITLE, page.getTitleText()) || StringUtils.equals(ALT_CAS_TITLE, page.getTitleText()) || StringUtils.equals(OLD_CAS_TITLE, page.getTitleText())) {
                        String password = Utils.decrypt(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString());
                        loginCAS(page, declaration.getUidUser(), password);
                        result = true;
                    } else {
                        log.debug("Unexpected page title : '" + page.getTitleText() + "'");
                    }
                } catch (IOException e) {
                    message = "Error while executing GPLIAutoConnection : URL " + GLPI_LOGIN_URL + " not found";
                    log.error(getLogMessage(), e);
                }
            } else {
                message = "Error while executing  GPLIAutoConnection :  declaration#" + declaration.getId() + "not found";
                log.error(getLogMessage());
            }
        } else {
            result = true;
        }
    }

    private WebClient initWebClient() {
        WebClient webClient = new WebClient(BrowserVersion.FIREFOX_38);
        webClient.getBrowserVersion().setUserAgent("MGU-QuartzJob");
        webClient.getBrowserVersion().setBrowserLanguage("fr");
        webClient.getOptions().setJavaScriptEnabled(false);
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(true);
        webClient.getOptions().setThrowExceptionOnScriptError(false);
        webClient.getOptions().setRedirectEnabled(true);
        webClient.getOptions().setCssEnabled(true);
        // ignore CSS errors
        webClient.setCssErrorHandler(new SilentCssErrorHandler());
        return webClient;
    }

    HtmlPage loginCAS(final HtmlPage initialPage, String username, String password) throws FailingHttpStatusCodeException, MalformedURLException, IOException {
        HtmlPage page = initialPage;
        int nbRetries = 0;
        final int maxRetries = 3;
        boolean loggedIn = false;
        while (!loggedIn && ++nbRetries < maxRetries) {
            try {
                if (StringUtils.equals(CAS_TITLE, page.getTitleText()) || StringUtils.equals(ALT_CAS_TITLE, page.getTitleText()) || StringUtils.equals(OLD_CAS_TITLE, page.getTitleText())) {
                    HtmlForm loginForm = null;
                    HtmlElement element = page.getElementById("fm1", false);
                    if (element != null && element instanceof HtmlForm) {
                        loginForm = (HtmlForm) element;
                    }
                    if (loginForm == null) {
                        log.debug("There is no login form in the page.");
                        return page;
                    }
                    log.debug("Filling in CAS form... Username: " + username);
                    loginForm.getInputByName("username").setValueAttribute(username);
                    loginForm.getInputByName("password").setValueAttribute(password);
                    HtmlSubmitInput button = loginForm.getInputByName("submit");
                    page = button.click();

                    log.debug("Rendered page title: " + page.getTitleText());
                    if (StringUtils.equals(CAS_TITLE, page.getTitleText()) || StringUtils.equals(ALT_CAS_TITLE, page.getTitleText()) || StringUtils.equals(OLD_CAS_TITLE, page.getTitleText())) {
                        log.error("Unable to login !");
                        throw new IOException("La connexion à GLPI a échoué.");
                    }
                    log.debug("Logged in as " + username + ".");
                } else {
                    log.debug("Logged in.");
                }
                loggedIn = true;
            } catch (FailingHttpStatusCodeException e) {
                if (e.getStatusCode() != 500 || nbRetries >= maxRetries) {
                    throw e;
                }
                log.warn("Error HTTP 500 occurred while trying to log in: " + e.getMessage());
                log.debug("Will retry in 250 ms...");
                try {
                    Thread.sleep(250L);
                } catch (InterruptedException ignored) {
                }
            } catch (IOException e) {
                throw e;
            }
        }
        return page;
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
