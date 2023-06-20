package com.linkeo.si.gestusr.services;

import com.linkeo.si.clientcas.client.RestCasClient;
import com.linkeo.si.commons.configuration.Config;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;

public class RestCasClientService {

    public static Logger logger = LoggerFactory.getLogger(RestCasClientService.class);

    private static final String CAS_CLIENT_USER = Config.getEnv("cas.client.user", "siuser");
    private static final String CAS_CLIENT_PASSWORD = Config.getEnv("cas.client.password", "g-OH4)_FgJ]BIMnsh4LdjFja");

    private RestCasClientService() {
    }

    private static RestCasClient casClientInstance;

    public static RestCasClient getCasClientInstance(String login, String password) {
        if (casClientInstance == null) {
            casClientInstance = new RestCasClient(login, password);
        }
        return casClientInstance;
    }

    public static ResponseEntity checkGetResponse(RestCasClient restCasClient, ResponseEntity response, String url, String logPrefix) {
        try {
            if (restCasClient == null || response == null || StringUtils.isEmpty(url)) {
                logger.debug((logPrefix == null ? "" : logPrefix + ": ") + "pour endpoint " + url + " restCasClient=" + restCasClient + ", response=" + response + ", url=" + url);
                return response;
            }
            Object body = response.getBody();
            // Si le client renvoie de l'html alors qu'on attend la réponse d'un web service,
            // cette première réponse correspond à la réponse du login de cas.
            // Il faut donc exécuter la requête une deuxième fois pour appeler cette fois-ci le web service
            if (body != null && body.toString().trim().startsWith("<!DOCTYPE html>")) {
                logger.debug((logPrefix == null ? "" : logPrefix + ": ") + "pour endpoint " + url + " deuxieme requete necessaire: premier body=" + body);
                response = restCasClient.get(url);
                logger.debug((logPrefix == null ? "" : logPrefix + ": ") + "pour endpoint " + url + " deuxieme body: "
                        + (response == null ? " response null " : response.getBody()));
                return response;
            }

        } catch (Exception exc) {
            exc.printStackTrace();
        }
        return response;

    }

    public static ResponseEntity executeGetUrl(String url, String logPrefix) {
        ResponseEntity response = null;
        try {
            logger.debug(logPrefix + ": URL (GET): " + url);

            //Client cas
            RestCasClient casClient = RestCasClientService.getCasClientInstance(CAS_CLIENT_USER, CAS_CLIENT_PASSWORD);

            response = casClient.get(url);

            if (response.getStatusCode().value() != 200 && response.getStatusCode().value() != 202) {
                logger.warn(logPrefix + ": Failed : HTTP error code : "
                        + response.getStatusCode().value());
            } else {
                response = RestCasClientService.checkGetResponse(casClient, response, url, logPrefix);
                logger.debug(logPrefix + ": Response : " + response.getBody());
            }
        } catch (Exception e) {
            logger.error(logPrefix + url + ": Error occured:", e);
        }
        return response;
    }

    public static ResponseEntity executePostUrl(String url, Object request, String logPrefix) {
        ResponseEntity response = null;
        try {
            logger.debug(logPrefix + ": URL (POST): " + url);
            //Client cas
            RestCasClient casClient = RestCasClientService.getCasClientInstance(CAS_CLIENT_USER, CAS_CLIENT_PASSWORD);
            response = casClient.post(url, request);
            if (response.getStatusCode().value() != 200 && response.getStatusCode().value() != 202) {
                logger.warn(logPrefix + ": Failed : HTTP error code : "
                        + response.getStatusCode().value());
            } else {
                response = RestCasClientService.checkGetResponse(casClient, response, url, logPrefix);
                logger.debug(logPrefix + ": Response : " + response.getBody());
            }
        } catch (Exception e) {
            logger.error(logPrefix + url + ": Error occured:", e);
        }
        return response;
    }
/*
    public static ResponseEntity checkPostResponse (RestCasClient restCasClient, ResponseEntity response, String url, Object requestBody, String logPrefix) {
        try {
            if (restCasClient == null || response == null || StringUtils.isEmpty(url)) {
                logger.debug((logPrefix == null ? "" : logPrefix + ": ") + "pour endpoint " + url + " restCasClient=" + restCasClient + ", response=" + response + ", url=" + url);
                return response;
            }
            Object body = response.getBody();
            if (body != null && body.toString().trim().startsWith("<!DOCTYPE html>")) {
                logger.debug((logPrefix == null ? "" : logPrefix + ": ") + "pour endpoint " + url + " deuxieme requete necessaire: premier body=" + body);
                response = restCasClient.post(url, requestBody);
                logger.debug((logPrefix == null ? "" : logPrefix + ": ") + "pour endpoint " + url + " deuxieme body: "
                        + (response == null ? " response null " : response.getBody()));
                return response;
            }

        } catch (Exception exc) {
            exc.printStackTrace();
        }
        return response;

    }
*/
}
