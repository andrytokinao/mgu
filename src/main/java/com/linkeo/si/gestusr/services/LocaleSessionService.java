package com.linkeo.si.gestusr.services;

import java.util.Locale;

public interface LocaleSessionService {
    public void setLocale(String locale);

    public void setLocale(Locale locale);

    public String getLocale();
}
