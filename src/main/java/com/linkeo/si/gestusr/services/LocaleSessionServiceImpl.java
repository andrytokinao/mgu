package com.linkeo.si.gestusr.services;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.RequestGlobals;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class LocaleSessionServiceImpl implements LocaleSessionService {

    private Logger log = LoggerFactory.getLogger(this.getClass());
    public static final String LOCALE_ATT_NAME = Config.getEnv("linkeo.mgu.session.locale", "fr");

    @Inject
    private RequestGlobals request;

    public void setLocale(String locale) {
        innerSetLocale(locale);
    }

    public void setLocale(Locale locale) {
        if (locale == null) {
            innerSetLocale(null);
        } else {
            setLocale(locale.toString());
        }
    }

    private void innerSetLocale(String locale) {
        log.debug("Setting session attribute '" + LOCALE_ATT_NAME + "' to " + locale);
        request.getRequest().getSession(true).setAttribute(LOCALE_ATT_NAME, locale);
    }

    public String getLocale() {
        return (String) request.getRequest().getSession(true).getAttribute(LOCALE_ATT_NAME);
    }
}
