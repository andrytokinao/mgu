package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.configuration.Config;
import net.sf.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by wfarhat on 13/05/2015.
 */


@Repository
public abstract class AbstractAction {

    protected final static String WS_CRM_DEMO_URL = Config.getEnv("crm.demo.urlBase","http://si-demo.linkeo.com/crm");
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    protected String message;
    protected boolean result;
    protected final int priority = 20;
    protected String donneesAction;
    protected Long idDeclaration;

    /*
     * todo Il faut spécifier les données partagées
     */

    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
        this.message = null;
        this.result = false;
    }

    public abstract void execute() throws Exception;

    public boolean getExecutionResult() {
        return result;
    }

    public String getExecutionMessage() {
        return message;
    }

    public int getPriority() {
        return priority;
    }

    public JSONObject buildJsonData(String[] params, String jsonParameters) {
        JSONObject jsonObject = JSONObject.fromObject(jsonParameters);
        Map<String, String> keyValueMap = new HashMap<>();
        for (String param : params) {
            if (jsonObject.containsKey(param)) {
                keyValueMap.put(param, jsonObject.get(param).toString());
            } else {
                log.warn("No key '" + param + "' in json data");
            }
        }
        return JSONObject.fromObject(keyValueMap);
    }

    protected String getLogPrefix() {
        return "declaration#" + idDeclaration;
    }

    protected String getLogMessage() {
        return getLogPrefix() + " " + message;
    }

    protected void showError(String message) {
        this.message = message;
        log.error(getLogMessage());
    }
}
