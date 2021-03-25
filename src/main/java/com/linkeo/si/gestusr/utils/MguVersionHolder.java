package com.linkeo.si.gestusr.utils;


import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ResourceBundle;

@Service
public class MguVersionHolder implements VersionHolder {
    private ResourceBundle webAppProperties = ResourceBundle.getBundle("webapp");

    private String appName = "";
    private String appVersion = "";
    private String appBuildTimestamp = "";

    @Override
    public String getAppName() {
        synchronized (appName) {
            if (StringUtils.isBlank(appName)) {
                appName = webAppProperties.getString("webapp.name");
            }
        }
        return appName;
    }

    @Override
    public String getAppVersion() {
        synchronized (appVersion) {
            if (StringUtils.isBlank(appVersion)) {
                appVersion = webAppProperties.getString("application.version");
            }
        }
        return appVersion;
    }

    @Override
    public String getAppBuildTimestamp() {
        synchronized (appBuildTimestamp) {
            if (StringUtils.isBlank(appBuildTimestamp)) {
                appBuildTimestamp = webAppProperties.getString("application.buildTime");
            }
        }
        return appBuildTimestamp;
    }
}
