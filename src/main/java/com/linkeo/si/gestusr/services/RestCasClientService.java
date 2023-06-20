package com.linkeo.si.gestusr.services;

import com.linkeo.si.clientcas.client.RestCasClient;
import com.linkeo.si.clientcas.util.RestClientUtils;
import com.linkeo.si.commons.configuration.Config;
import org.apache.commons.codec.Charsets;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.CookieStore;
import org.apache.http.config.Lookup;
import org.apache.http.cookie.Cookie;
import org.apache.http.cookie.CookieSpecProvider;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.CookieSpecRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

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

    public static ResponseEntity checkGetResponse(RestCasClient restCasClient, ResponseEntity response, String url, String logPrefix){
        try {
            if(restCasClient == null || response == null || StringUtils.isEmpty(url)){
                logger.debug((logPrefix == null ? "" : logPrefix+": ")+"pour endpoint "+url+" restCasClient="+restCasClient+", response="+response+", url="+url);
                return response;
            }
            Object body = response.getBody();
            // Si le client renvoie de l'html alors qu'on attend la réponse d'un web service,
            // cette première réponse correspond à la réponse du login de cas.
            // Il faut donc exécuter la requête une deuxième fois pour appeler cette fois-ci le web service
            if (body != null && body.toString().trim().startsWith("<!DOCTYPE html>")) {
                logger.debug((logPrefix == null ? "" : logPrefix+": ")+"pour endpoint "+url+" deuxieme requete necessaire: premier body="+body);
                response = restCasClient.get(url);
                logger.debug((logPrefix == null ? "" : logPrefix+": ")+"pour endpoint "+url+" deuxieme body: "
                        +(response == null ? " response null " : response.getBody()));
                return response;
            }

        }
        catch (Exception exc){
            exc.printStackTrace();
        }
        return response;

    }

    public static ResponseEntity executeGetUrl(String url, String logPrefix) {
        ResponseEntity response = null;
        try {
            logger.debug(logPrefix+": URL (GET): " + url);

            //Client cas
            RestCasClient casClient = RestCasClientService.getCasClientInstance(CAS_CLIENT_USER, CAS_CLIENT_PASSWORD);

            response = casClient.get(url);

            if (response.getStatusCode().value() != 200 && response.getStatusCode().value() != 202) {
                logger.warn(logPrefix+": Failed : HTTP error code : "
                        + response.getStatusCode().value());
            } else {
                response = RestCasClientService.checkGetResponse(casClient,response,url,logPrefix);
                logger.debug(logPrefix+": Response : " + response.getBody());
            }
        } catch (Exception e) {
            logger.error(logPrefix + url + ": Error occured:", e);
        }
        return response;
    }

        public static ResponseEntity executePostUrl(String url, Object request, String logPrefix) {
        ResponseEntity response = null;
        try {
            logger.debug(logPrefix+": URL (POST): " + url);

            //Client cas
            RestCasClient casClient = RestCasClientService.getCasClientInstance(CAS_CLIENT_USER, CAS_CLIENT_PASSWORD);

            response = posta(url, request);

            if (response.getStatusCode().value() != 200 && response.getStatusCode().value() != 202) {
                logger.warn(logPrefix+": Failed : HTTP error code : "
                        + response.getStatusCode().value());
            } else {
                response = RestCasClientService.checkGetResponse(casClient,response,url,logPrefix);
                logger.debug(logPrefix+": Response : " + response.getBody());
            }
        } catch (Exception e) {
            logger.error(logPrefix + url + ": Error occured:", e);
        }
        return response;
    }
    private static  Map<String, Lookup<CookieSpecProvider>> cookieSpecProviders = new HashMap();
    private static Map<String, CookieStore> cookieStores = new HashMap();
    private static String LOGIN_FRAGMENT = "<input class=\"login-button\" name=\"submit\" accesskey=\"l\" value=\"Connexion\" tabindex=\"4\" type=\"submit\" />";

    private static String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/101.0.4951.54 Safari/537.36";

    public static <T> String convert(T body) {
        if (body == null) {
            return null;
        } else {
            return byte[].class.equals(body.getClass()) ? new String((byte[])((byte[])body), Charsets.UTF_8) : body.toString();
        }
    }
    private static String LOGIN_FAILED_FRAGMENT = "<div id=\"loginstatus\" class=\"errors\">Les informations transmises n'ont pas permis de vous authentifier.</div>";

    private static String username;
    private static String password;

    private static  Map<String, String> casUrls = new HashMap();
    private static Object login(String urlApp, Class clazz) throws Exception {
        Cookie cookie = null;
        Iterator i$ = ((CookieStore)RestCasClientService.cookieStores.get(urlApp)).getCookies().iterator();

        while(i$.hasNext()) {
            Cookie c = (Cookie)i$.next();
            if (null != c && "/lnkas".equalsIgnoreCase(c.getPath())) {
                cookie = c;
            }
        }

        if (null == cookie) {
            throw new Exception("CAS cookie not found");
        } else {
            RestCasClientService.casUrls.put(urlApp, "https://" + cookie.getDomain() + cookie.getPath() + "/");
            HttpHeaders headers = new HttpHeaders();
            headers.add("User-Agent", USER_AGENT);
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> map = new LinkedMultiValueMap();
            map.add("username", username);
            map.add("password", password);
            map.add("lt", "e1s1");
            map.add("_eventId", "submit");
            map.add("submit", "Connexion");
            ResponseEntity response = null;

            try {
                response = RestClientUtils.post((String)RestCasClientService.casUrls.get(urlApp) + "login", new HttpEntity(map, headers), (Lookup)RestCasClientService.cookieSpecProviders.get(urlApp), (CookieStore)RestCasClientService.cookieStores.get(urlApp), clazz);
            } catch (Exception var8) {
                return Boolean.FALSE;
            }

            if (null == response) {
                throw new Exception("no response");
            } else if (null == response.getStatusCode()) {
                throw new Exception("no status");
            } else if (200 != response.getStatusCode().value()) {
                throw new Exception("status " + response.getStatusCode().value());
            } else {
                Object body = response.getBody();
                if (body != null && convert(body).toString().contains(LOGIN_FAILED_FRAGMENT)) {
                    throw new Exception("login/password not allowed");
                } else if (body != null && !RestCasClientService.convert(body).toString().contains(LOGIN_FRAGMENT)) {
                    if (body != null && !RestCasClientService.convert(body).toString().contains("Vous vous êtes authentifié(e) auprès du Service Central d'Authentification.")) {
                        return response;
                    } else {
                        return Boolean.TRUE;
                    }
                } else {
                    return Boolean.FALSE;
                }
            }
        }
    }

    public static ResponseEntity posta(String url, Object requestBody) throws Exception {
        String urlApp = (new URL(url)).getHost() + "/" + (new URL(url)).getPath().split("/")[1];
        if (null == RestCasClientService.cookieSpecProviders.get(urlApp)) {
            RestCasClientService.cookieSpecProviders.put(urlApp, CookieSpecRegistries.createDefault());
        }

        if (null == RestCasClientService.cookieStores.get(urlApp)) {
            RestCasClientService.cookieStores.put(urlApp, new BasicCookieStore());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.add("User-Agent", USER_AGENT);
        ResponseEntity response = RestClientUtils.post(url, new HttpEntity(requestBody,headers), (Lookup)RestCasClientService.cookieSpecProviders.get(urlApp), (CookieStore)RestCasClientService.cookieStores.get(urlApp), (Class) null );
        if (null == response) {
            throw new Exception("no response");
        } else if (null == response.getStatusCode()) {
            throw new Exception("no status");
        } else if (200 != response.getStatusCode().value()) {
            throw new Exception("status " + response.getStatusCode().value());
        } else {
            Object body = response.getBody();
            if (body != null && !RestCasClientService.convert(body).toString().contains(LOGIN_FRAGMENT)) {
                return response;
            } else {
                int retry = 3;

                boolean logged;
                Object object;
                for(logged = false; retry > 0 && !logged; logged = (Boolean)object) {
                    --retry;
                    object = login(urlApp, (Class)null);
                    if (object != null && object instanceof ResponseEntity) {
                        return (ResponseEntity)object;
                    }
                }

                if (!logged) {
                    throw new Exception("login failed after 3 attemps");
                } else {
                    return RestClientUtils.get(url, new HttpEntity(headers), (Lookup)RestCasClientService.cookieSpecProviders.get(urlApp), (CookieStore)RestCasClientService.cookieStores.get(urlApp), (Class)null);
                }
            }
        }
//        if(!org.springframework.util.StringUtils.hasLength(url)) return null;
//        String urlApp = new URL(url).getHost() + "/" + new URL(url).getPath().split("/")[1];
//        if (null == this.cookieSpecProviders.get(urlApp)) {
//            this.cookieSpecProviders.put(urlApp, CookieSpecRegistries.createDefault());
//        }
//
//        if (null == this.cookieStores.get(urlApp)) {
//            this.cookieStores.put(urlApp, new BasicCookieStore());
//        }
//        RestTemplate restTemplate = new RestTemplate();
//
//
//        org.apache.http.client.HttpClient httpClient = HttpClientBuilder.create()
//                .setDefaultCookieSpecRegistry((Lookup)this.cookieSpecProviders.get(urlApp))
//                .setDefaultCookieStore((CookieStore) this.cookieStores.get(urlApp))
//                .setRedirectStrategy(new LaxRedirectStrategy())
//                .build();
//
//        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
//        factory.setHttpClient(httpClient);
//
//        restTemplate.setRequestFactory(factory);
//        restTemplate.getMessageConverters().add(0, new StringHttpMessageConverter(Charset.forName("UTF-8")));
//
//        return restTemplate.postForEntity(url, object, (Class)null);
    }


}
