package com.linkeo.si.gestusr.services;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.ws.LinkeoServiceClient;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.xmlrpc.client.*;
import org.apache.xmlrpc.common.XmlRpcStreamRequestConfig;

import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Vector;

/**
 * Client Optimail
 * Cette classe peut être partagée (singleton)
 */
public class ClientXmlRpcOptimail implements LinkeoServiceClient {
    private static final Log log = LogFactory.getLog(ClientXmlRpcOptimail.class);
    private final static int DEFAULT_CONNECTION_TIME_OUT = 60 * 1000;
    private final static int DEFAULT_REPLY_TIME_OUT = 60 * 1000;
    private String DEV_TARGET_URL = Config.getEnv("ClientXmlRpcOptimail.url", "http://optimail-lnk.linkeo.com/xmlrpc/");
    private String PROD_TARGET_URL = Config.getEnv("ClientXmlRpcOptimail.url", "http://optimail-lnk.linkeo.com/xmlrpc/");
    private String SERVER_LOGIN = Config.getEnv("ClientXmlRpcOptimail.urlLogin", "vida");
    private String SERVER_PASSWORD = Config.getEnv("ClientXmlRpcOptimail.urlPassword", "vida");
    private XmlRpcClient client = null;

    private final static String DEFAULT_METHOD_NAME = "system.authenticate";
    /* SI-5763: modification quota des boites mails : passer le quota a 0 */
    private final static String DEFAULT_MAIL_QUOTA = "0";

    public ClientXmlRpcOptimail() {
        this(true);
    }

    public ClientXmlRpcOptimail(boolean bDev) {
        initConfig(bDev);
    }

    private void initConfig(boolean bDev) {
        try {
            // create configuration
            XmlRpcClientConfigImpl config = new XmlRpcClientConfigImpl();
            config.setServerURL(new URL((bDev ? DEV_TARGET_URL
                    : PROD_TARGET_URL)));
            config.setEnabledForExtensions(false);

            config.setEnabledForExceptions(false);
            config.setContentLengthOptional(true);
            config.setConnectionTimeout(DEFAULT_CONNECTION_TIME_OUT);
            config.setReplyTimeout(DEFAULT_REPLY_TIME_OUT);

            client = new XmlRpcClient();
            // use Commons HttpClient as transport
            client.setTransportFactory(new MyXmlRpcCommonsTransportFactory(
                    client));

            // set configuration
            client.setConfig(config);

        } catch (MalformedURLException exc) {
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }

    public String optimailInscription(String email, String nom, String prenom, String password, String login) {
        try {
            if (StringUtils.isBlank(email) || !StringUtils.contains(email, '@')) {
                return "Email null ou invalide";
            }
            String sIdEts;

            Vector params = new Vector();
            params.removeAllElements();
            params.addElement(SERVER_LOGIN);
            params.addElement(SERVER_PASSWORD);
            params.addElement("get_optimail_ets_by_domain");
            params.addElement("linkeo.com");
            Object result = client.execute(DEFAULT_METHOD_NAME, params);
            if (result != null && result instanceof HashMap) {
                sIdEts = (String) ((HashMap) result).get("id_entreprise");
            } else {
                return "Entreprise Linkeo.com introuvable dans Optimail";
            }
            params.removeAllElements();

            return optimailAddUser(email, nom, prenom, password, sIdEts, DEFAULT_MAIL_QUOTA, login);
            //TODO
            //Ajouter dans les groupes
        } catch (Exception exc) {
            log.error(exc.getMessage());
            return exc.getMessage();
        }
    }

    private String optimailAddUser(String email, String nom, String prenom, String password, String sIdEts,
                                   String sQuotaBytes, String login) {
        Vector params = new Vector();
        Hashtable mapping = new Hashtable();
        Object result = null;
        log.info("optimailAddUser " + sIdEts);

        try {
            String idUser = getIdUserByEmail(email);
            mapping.clear();
            params.removeAllElements();
            params.addElement(SERVER_LOGIN);
            params.addElement(SERVER_PASSWORD);
            params.addElement("add_optimail_user");
            // Param obligatoire : email, quota_bytes, nom and prenom

            mapping.put("email", email);
            //mapping.put("login", Utils.cleanUp(prenom) + "." + Utils.cleanUp(nom));
            mapping.put("login", login);
            mapping.put("quota_bytes", sQuotaBytes);
            mapping.put("nom", nom);
            mapping.put("prenom", prenom);
            mapping.put("password", password);
            mapping.put("name", prenom + " " + nom);
            params.addElement(mapping);
            params.addElement(sIdEts);

            result = client.execute(DEFAULT_METHOD_NAME, params);

            if (result == null || !(result instanceof HashMap)) {
                return (result == null ? "Erreur lors de la création du compte Optimail" : result.toString());
            }
        } catch (Exception exc) {
            if (result != null)
                log.debug("result : " + result);
            return exc.getMessage();
        }

        return null;

    }

    public String optimailUpdateUser(String email, String nom, String prenom) {
        if (StringUtils.isEmpty(email))
            return "Email vide pour l'appel optimailUpdateUser ";

        String idUser = getIdUserByEmail(email);
        if (idUser == null) {
            return "Le compte Optimail n'existe pas pour l'adresse " + email;
        }
        Vector params = new Vector();
        Hashtable mapping = new Hashtable();
        Object result = null;
        try {
            mapping.clear();
            params.removeAllElements();
            params.addElement(SERVER_LOGIN);
            params.addElement(SERVER_PASSWORD);
            params.addElement("modify_optimail_user");

            mapping.put("nom", nom);
            mapping.put("prenom", prenom);
            mapping.put("name", prenom + " " + nom);
            params.addElement(idUser);
            params.addElement(mapping);
            result = client.execute(DEFAULT_METHOD_NAME, params);

            if (result == null || result instanceof String) {
                return (result == null ? "Erreur lors de la modification du compte Optimail" : result.toString());
            }
        } catch (Exception exc) {
            if (result != null)
                log.debug("result : " + result);
            return exc.getMessage();
        }

        return null;
    }

    public String optimailUpdateUserForDepart(String email, String emailRedirect, String autoResponse) {
        if (StringUtils.isEmpty(email))
            return "Email vide pour l'appel optimailUpdateUserForDepart ";
        String idUser = getIdUserByEmail(email);
        if (idUser == null) {
            return "Le compte Optimail n'existe pas pour l'adresse " + email;
        }
        Vector params = new Vector();
        Hashtable mapping = new Hashtable();
        Object result = null;
        try {
            mapping.clear();
            params.removeAllElements();
            params.addElement(SERVER_LOGIN);
            params.addElement(SERVER_PASSWORD);
            params.addElement("modify_optimail_user");

            mapping.put("password", "exit-" + Utils.generatePassword());
            mapping.put("onvacation", "1");
            mapping.put("vacation_text", autoResponse);
            params.addElement(idUser);
            params.addElement(mapping);
            result = client.execute(DEFAULT_METHOD_NAME, params);

            if (result == null || result instanceof String) {
                return (result == null ? "Erreur lors de la modification du compte Optimail" : result.toString());
            }

            //TODO
            //Redirection, emailRedirect peut etre null
            if (emailRedirect != null) {
                log.debug("successfully doing nothing for emailRedirect=" + emailRedirect);
            }
            //Retirer des groupes
            //Mettre dans groupe DEPART
        } catch (Exception exc) {
            if (result != null)
                log.debug("result : " + result);
            return exc.getMessage();
        }

        return null;
    }

    public String getIdUserByEmail(String email) {
        return getIdUserByEmail(email, "id_user");
    }
    public String getIdUserByLogin(String login) { return getIdUserByLogin(login, "id_user"); }

    public String getIdUserByEmail(String email, String value) {
        try {
            Vector params = new Vector();
            params.addElement(SERVER_LOGIN);
            params.addElement(SERVER_PASSWORD);
            params.addElement("get_optimail_user_by_email");
            params.addElement(email);
            Object result = client.execute(DEFAULT_METHOD_NAME, params);
            if (result != null && result instanceof HashMap) {
                HashMap r = (HashMap) result;
                String sIduserEmail = (String) r.get(value);
                r.clear();
                return sIduserEmail;
            }

        } catch (Exception exc) {

        }
        return null;
    }

    public String getIdUserByLogin(String login, String value) {
        try {
            Vector params = new Vector();
            params.addElement(SERVER_LOGIN);
            params.addElement(SERVER_PASSWORD);
            params.addElement("get_optimail_user_by_login");
            params.addElement(login);
            Object result = client.execute(DEFAULT_METHOD_NAME, params);
            if (result != null && result instanceof HashMap) {
                HashMap r = (HashMap) result;
                String sIduserEmail = (String) r.get(value);
                r.clear();
                return sIduserEmail;
            }

        } catch (Exception exc) {

        }
        return null;
    }
}

class MyXmlRpcLiteTransport extends XmlRpcLiteHttpTransport {
    XmlRpcClient client;

    public MyXmlRpcLiteTransport(XmlRpcClient client) {
        super(client);
    }

    protected Object readResponse(XmlRpcStreamRequestConfig pConfig,
                                  java.io.InputStream pStream) {
        try {
            String str = "";
            int c = -1;
            while ((c = pStream.read()) != -1) {
                str += (char) c;
            }

            return super.readResponse(pConfig, new ByteArrayInputStream(str
                    .getBytes("UTF-8")));
        } catch (Exception exc) {
            exc.printStackTrace();
            return exc.getMessage();
        }
    }
}

class MyXmlRpcCommonsTransportFactory extends XmlRpcCommonsTransportFactory {
    private MyXmlRpcLiteTransport transport;

    public MyXmlRpcCommonsTransportFactory(XmlRpcClient client) {
        super(client);
        transport = new MyXmlRpcLiteTransport(client);
    }

    public XmlRpcTransport getTransport() {
        return transport;
    }
}
