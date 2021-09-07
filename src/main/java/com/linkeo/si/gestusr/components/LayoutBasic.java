package com.linkeo.si.gestusr.components;


import com.linkeo.si.gestusr.services.LocaleSessionService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.MguVersionHolder;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.Asset;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import java.util.Date;
import java.util.Locale;

/**
 * Layout component for pages of application.
 */
@Import(stylesheet={ "layout/layoutBasic.css", "context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css" },
		library={"context:layout/js/jquery-1.4.2.min.js", "context:layout/js/jquery-noconflict.js", "context:mybootstrap/js/bootstrap.js"})
public class LayoutBasic {
	/** The page title, for the &lt;title&gt; and the page-title elements. */
	@SuppressWarnings("unused")
	@Property
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String title;

	/** The page sub-title, for the page_info element. */
	@SuppressWarnings("unused")
	@Property
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String subTitle;

	/** The flag autoRefreshPage, to reload the page every 'autoRefreshPageInterval' seconds. */
	@Parameter(required = false, value = "false", defaultPrefix = BindingConstants.LITERAL)
	private Boolean autoRefreshPage;

	@Parameter(required = false, value = "30", defaultPrefix = BindingConstants.LITERAL)
	private String autoRefreshPageInterval;

	/** The flag displayNavBar, to display the nav bar, or not. */
	@Parameter(required = false, value = "false", defaultPrefix = BindingConstants.LITERAL)
	@Property
	private Boolean displayNavBar;

	public String getNoNavClass() {
		return (Boolean.TRUE.equals(displayNavBar) ? "" : "nonav");
	}

	@Inject
	@Path("layout/images/ajax-loader_48.gif")
	private Asset loadingImage;

	@Environmental
	private JavaScriptSupport renderSupport;

	private String user;
	private String userName;
	private String userFullName;

	@SuppressWarnings("unused")
	@Inject
	@Property
	private Request request;

	@Inject
	private ComponentResources resources;

	@Inject
	private SecurityService securityService;

	@Inject
	private MguVersionHolder versionHolder;

	@AfterRender
	void afterRender() {
	//	renderSupport.addScript(String.format("new NavBarLoading('%s');", loadingImage.toClientURL()));
	}

	public String getUserName() {
		if (userName == null) {
			userName = securityService.getUserName();
		}
		return userName;
	}

	public String getFullUserName() {
		if (userFullName == null) {
			userFullName = securityService.getFullUserName();
		}
		return userFullName;
	}

	public String getUser() {
		if (user == null) {
			user = securityService.getUserID();
		}
		return user;
	}

	public String getExecEnv() {
		return CoreUtils.getExecEnv();
	}

	public boolean getExecEnvIsProd() {
		return CoreUtils.isEnvProd();
	}

	private String mainRole;
	public String getMainRole() {
		if (mainRole == null) {
			mainRole = securityService.getUserMainSecurityRole();
			if (StringUtils.isNotBlank(mainRole)) {
				mainRole = "[" + mainRole + "]";
			}
		}
		return mainRole;
	}

	public Boolean getAutoRefreshPage() {
		return autoRefreshPage;
	}

	public void setAutoRefreshPage(Boolean autoRefreshPage) {
		this.autoRefreshPage = autoRefreshPage;
	}

	public String getAutoRefreshPageInterval() {
		return autoRefreshPageInterval;
	}

	public void setAutoRefreshPageInterval(String autoRefreshPageInterval) {
		this.autoRefreshPageInterval = autoRefreshPageInterval;
	}

	public Integer getCurrentYear() {
		return DateUtils.extractYear(new Date());
	}

	public String getRenderedPage() {
		return resources.getPageName();
	}

	public String getAppVersion() {
		return versionHolder.getAppVersion();
	}

	@Inject
	private LocaleSessionService localeSessionService;

	@OnEvent(value = "action", component = "locale_frFR")
	void changeLocaleToFr() {
		localeSessionService.setLocale(Locale.FRANCE);
	}

	@OnEvent(value = "action", component = "locale_enUS")
	void changeLocaleToEnUs() {
		localeSessionService.setLocale(Locale.US);
	}

	@OnEvent(value = "action", component = "locale_enAU")
	void changeLocaleToEnAu() {
		localeSessionService.setLocale(new Locale("en", "AU"));
	}

}
