package com.linkeo.si.gestusr.components;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.PersistentLocale;
import org.apache.tapestry5.services.Request;

import java.util.Locale;

/**
 * Layout component for pages of application buttonrules.
 */
@Import(stylesheet = { "context:css/reset.css", "context:css/typography.css", "context:css/main.css" }, library = { "context:js/application.js" })
public class Layout {

    private static final String WCB2_EXTRANET_BASEURL = Config.getEnv("url.wcb2-extranet.baseUrl", "/extranet");
    private static final String WCB2_EXTRANET_URL = Config.getEnv("url.wcb2-extranet.installation", WCB2_EXTRANET_BASEURL + "/installation/index");

    private static final Boolean USE_WCB2_EXTRANET_MENU = Config.getEnvAsBoolean("wcb2-extranet.use_external_menu", true);

	/**
	 * The page title, for the <title> element and the <h1>element.
	 */
	@Property
	@Parameter(required = true, defaultPrefix = BindingConstants.LITERAL)
	private String title;

	/** The page name. */
	@Property
	private String pageName;

	/** The app version. */
	@Property
	@Inject
	@Symbol(SymbolConstants.APPLICATION_VERSION)
	private String appVersion;

	@Inject
	private SecurityService securityService;

	@Inject
	@Property
	private Request request;

	/**
	 * Gets the exec env.
	 * 
	 * @return the exec env
	 */
	public String getExecEnv() {
		return CoreUtils.getExecEnv();
	}

	/**
	 * Gets the exec env is prod.
	 * 
	 * @return the exec env is prod
	 */
	public boolean getExecEnvIsProd() {
		return CoreUtils.isEnvProd();
	}
	
	public String getUrlWCB2ExtranetInstallation() {
		return WCB2_EXTRANET_URL;
	}

    public String getBaseUrlWCB2Extranet() {
        return WCB2_EXTRANET_BASEURL;
    }

    public boolean getUseWCB2ExtranetMenu() {
        return USE_WCB2_EXTRANET_MENU && StringUtils.isNotBlank(WCB2_EXTRANET_URL);
    }

	@Inject
	private PersistentLocale persistentLocale;

	@OnEvent(value = "action", component = "locale_fr")
	void changeLocaleToFr() {
		persistentLocale.set(new Locale("fr"));
	}

	@OnEvent(value = "action", component = "locale_en")
	void changeLocaleToEn() {
		persistentLocale.set(new Locale("en"));
	}
}
