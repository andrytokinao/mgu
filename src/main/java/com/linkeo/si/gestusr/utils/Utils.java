package com.linkeo.si.gestusr.utils;

import com.atlassian.jira.rpc.exception.RemoteAuthenticationException;
import com.atlassian.jira.rpc.exception.RemoteException;
import com.atlassian.jira.rpc.exception.RemotePermissionException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.jira.rpc.soap.jirasoapservice_v2.JiraSoapService;
import com.linkeo.jira.rpc.soap.jirasoapservice_v2.JiraSoapServiceServiceLocator;
import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.commons.directory.*;
import com.linkeo.si.gestusr.actions.*;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.*;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.LdapMembers;
import com.linkeo.si.gestusr.services.*;
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import net.sf.json.util.JSONUtils;
import org.apache.axis.encoding.Base64;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.DistinguishedName;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.AndFilter;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.LikeFilter;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.naming.Name;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.ModificationItem;
import javax.xml.bind.DatatypeConverter;
import javax.xml.rpc.ServiceException;
import java.io.IOException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * Created by wfarhat on 04/06/2015.
 */
public class Utils {
    /**
     * The logger.
     */
    protected static final Logger logger = Logger.getLogger(Utils.class);
    public static final String SERVICE_LDAP = "ldap";
    public static final String SERVICE_LDAP_FORMER = "former_people";
    public static final String SERVICE_JIRA = "jira";
    public static final String SERVICE_DECLARATION = "declaration";
    public static final String SERVICE_CRM_USER = "user";
    public static final String SERVICE_CRM_COMMERCIAL = "commercial";
    public static final String SERVICE_OPTIMAIL = "optimail";
    public static final String MAIL_ARRIVAL_PREFIX = "MAIL_ARRIVAL_";
    public static final String MAIL_DEPARTURE_PREFIX = "MAIL_DEPARTURE_";
    public static final String MAIL_REGISTRATION_PREFIX = "MAIL_REGISTRATION_";
    public static final Integer GROUPS_DEPART_OPTIMAIL = 1286;
    public static final Integer OFFICE_VIRTUAL = Config.getEnvAsInteger("bureau.virtuelle", 26);
    public static final String UNDEFINED_WORK = "NON_DEFINI";
    public static final String VALIDATION_REQUIRED = "required";
    public static final String NO_VALIDATION_REQUIRED = "none";
    public static final String PWD_DEPARTURE_PREFIX = "Exit";
    public static final String MAIL_VACATION_WITH_RSP_PREFIX = "MAIL_VACATION_WITH_RSP_";
    public static final String MAIL_VACATION_WITHOUT_RSP_PREFIX = "MAIL_VACATION_WITHOUT_RSP_";
    public static final String MAIL_SENDING_ACCESS_PREFIX = "MAIL_SENDING_ACCESS_";
    public static final String PHONE_NUMBER_LINKEO = Config.getEnv("phone.linkeo", "09.72.67.01.67");
    public static final Integer MAIL_SENDING_ACCESS_PRIORITY = Config.getEnvAsInteger("mail.sending.access.priority", 100);
    public static final Long ID_DECLARATION_SENDING_ACCESS = Config.getEnvAsLong("declaration.sending.access", Long.valueOf(0));
    public static final String EMPTY_VALUES = "∅";
    public static final Integer SKIP_MONTH_TREATMENT = Config.getEnvAsInteger("skip.month.treatment", 3);
    public static final String FORMAT_DATE = "dd MMM yyyy";
    public static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssz");

    public static final String SERVER_LOGIN = Config.getEnv("zim.admin.login","admin@testlinkeo.com");
    public static final String SERVER_PASSWORD = Config.getEnv("zim.admin.psswd","D4CnaT49m");
    public static final String TARGET_URL = Config.getEnv("zim.test.host","zim.testlinkeo.com");
    public static final String TARGET_PORT = Config.getEnv("zim.test.port","7071");
    // ZIMBRA
    public static final String SERVER_LOGIN = Config.getEnv("zim.admin.login", "admin@testlinkeo.com");
    public static final String SERVER_PASSWORD = Config.getEnv("zim.admin.psswd", "D4CnaT49m");
    public static final String TARGET_URL = Config.getEnv("zim.test.host", "zim.testlinkeo.com");
    public static final String TARGET_PORT = Config.getEnv("zim.test.port", "7071");
    public static final String ZIMBRA_DOMAIN_TEST = Config.getEnv("zim.test.email.domain","testlinkeo.com");
    public static final String MAIL_TEST_LIST_DIFFUSION = "linkeo.diffusion@testlinkeo.com";

    public static final String COS_DECLARATION = Config.getEnv("mgu.arrivee.cos","declaration_arrive_5gb");
    public static final String COS_DECLARATION_DEPARTURE = Config.getEnv("mgu.depart.cos","declaration_leaving_0gb");
    public static final String DEFAULT_COS = Config.getEnv("mgu.default.cos","default");
    public static final String DEFAULT_EMAIL_REDIRECT = Config.getEnv("mgu.default.email.redirect","miara.ramanitriniaina@linkeo.com");
    public static final String DEFAULT_QUOTA_ACCOUNT = Config.getEnv("mgu.default.quota","0");// Octets

    /**
     * Helper classes cannot be instanciated.
     */
    private Utils() {
    }

    public static String generatePassword() {

        char[] pswd = RandomPasswordGenerator.generatePswd(11, 11, 2, 3, 0);
        return new String(pswd);
    }

    public static String encrypt(String password) {
        StringBuilder crypte = new StringBuilder();
        for (int i = 0; i < password.length(); i++) {
            int c = password.charAt(i) ^ 48;
            crypte.append((char) c);
        }
        return crypte.toString();
    }

    public static String decrypt(String password) {
        StringBuilder aCrypter = new StringBuilder();
        for (int i = 0; i < password.length(); i++) {
            int c = password.charAt(i) ^ 48;
            aCrypter.append((char) c);
        }
        return aCrypter.toString();
    }

    public static String generateUid(String rawFirstName, String rawLastName) throws IllegalArgumentException {
        String firstName = cleanUp(rawFirstName);
        String lastName = cleanUp(rawLastName);

        if (StringUtils.isBlank(lastName)) {
            throw new IllegalArgumentException("Last name cannot be empty (make sure that they contains at least one allowed character)");
        }

        String uid = String.format("%s%s", (StringUtils.isNotEmpty(firstName) ? firstName.charAt(0) : ""), lastName);
        return uid;
    }

    public static boolean isUidExistsInFormerLDAP(FormerPeopleDao peopleDao, String uid) {
        return ldapGetFormerPeopleByUid(peopleDao, uid) != null;
    }

    public static People ldapGetFormerPeopleByUid(FormerPeopleDao peopleDao, String uid) {
        if (StringUtils.isEmpty(uid) || peopleDao == null)
            return null;
        try {
            return peopleDao.findByUid(uid);
        } catch (Exception ignored) {
            // we don't care
        }
        return null;
    }

    public static boolean isUidExistsInLDAP(PeopleDao peopleDao, String uid) {
        return ldapGetPeopleByUid(peopleDao, uid) != null;
    }

    public static People ldapGetPeopleByUid(PeopleDao peopleDao, String uid) {
        if (StringUtils.isEmpty(uid) || peopleDao == null)
            return null;
        try {
            return peopleDao.findByUid(uid);
        } catch (Exception ignored) {
            // we don't care
        }
        return null;
    }
    //formerPeopleDAO
    public static People ldapGetPeopleByUid(FormerPeopleDao formerPeopleDao, String uid) {
        if (StringUtils.isEmpty(uid) || formerPeopleDao == null)
            return null;
        try {
            return formerPeopleDao.findByUid(uid);
        } catch (Exception ignored) {
            // we don't care
        }
        return null;
    }

    /**
     * Generate login firstname.lastname for the given parameters
     *
     * @param rawFirstName (can be null or empty)
     * @param rawLastName  (cannot be null nor empty
     * @return
     * @throws IllegalArgumentException
     */
    public static String generateLogin(String rawFirstName, String rawLastName) throws IllegalArgumentException {
        String firstName = cleanUp(rawFirstName);
        String lastName = cleanUp(rawLastName);
        if (StringUtils.isEmpty(lastName))
            return null;
        StringBuilder mailBuilder = new StringBuilder();
        if (StringUtils.isNotEmpty(firstName)) {
            mailBuilder.append(firstName);
            mailBuilder.append(".");
        }
        mailBuilder.append(lastName);
        return mailBuilder.toString();
    }

    /**
     * Generate email from parameters and verify
     *
     * @param declarationService
     * @param rawFirstName
     * @param rawLastName
     * @return
     */
    public static String generateValidLogin(DeclarationService declarationService, String rawFirstName, String rawLastName) {
        int suffix = 0;
        String login = generateLogin(rawFirstName, rawLastName);
        String testLogin = login;
        while (emailExistsWithLogin(declarationService, testLogin)) {
            suffix++;
            testLogin = String.format("%s%d", login, suffix);
        }
        return testLogin;
    }

    /**
     * Generate a linkeo email from login
     *
     * @param login
     * @return
     * @throws IllegalArgumentException
     */
    public static String generateEmail(String login) throws IllegalArgumentException {
        StringBuilder mailBuilder = new StringBuilder(login);
        mailBuilder.append("@linkeo.com");
        return mailBuilder.toString();
    }

    /**
     * Verify if login (email) exists in Optimail
     *
     * @param declarationService
     * @param login
     * @return
     */
    public static Boolean emailExistsWithLogin(DeclarationService declarationService, String login) {
        return isEmailWithLoginExistsInOptimail(login)
                || isEmailWithLoginExistsInPendingDeclaration(declarationService, login);
    }

    public static Boolean emailExistsWithLogin(DeclarationService declarationService, ClientZimbraService clientZimbraService, String login) {
        return isEmailWithLoginExistsInOptimail(login, clientZimbraService)
                || isEmailWithLoginExistsInPendingDeclaration(declarationService, login);
    }

    public static boolean isEmailWithLoginExistsInOptimail(String login, ClientZimbraService clientZimbraService) {
        return clientZimbraService.findAccountZimbraByIdUser(login) != null;
    }

    public static boolean isEmailWithLoginExistsInPendingDeclaration(DeclarationService declarationService, String login) {
        String mailLinkeo = generateEmail(login);
        return (declarationService.getDeclarationByMail(mailLinkeo) != null || declarationService.getDeclarationByLogin(login) != null);
    }

    public static boolean isUidExistsInPendingDeclaration(DeclarationService declarationService, String uid) {
        return declarationService.existsByProperty("uid_user", uid);
    }

    /**
     * Tests if uid exists in different services: ldap, jira OR pending declaration
     *
     * @param declarationService
     * @param peopleDao
     * @param formerPeopleDao
     * @param uid
     * @return
     */
    public static boolean uidExists(DeclarationService declarationService, PeopleDao peopleDao,
                                    CrmUtilisateurDao crmUtilisateurDao, CommercialDao commercialDao,
                                    FormerPeopleDao formerPeopleDao, String uid) {
        return isUidExistsInFormerLDAP(formerPeopleDao, uid)
                || isUidExistsInLDAP(peopleDao, uid)
                || isUidExistsInPendingDeclaration(declarationService, uid)
                || isUidExistsInJira(uid) || isUidExistsInCrmUtilisateur(crmUtilisateurDao, uid)
                || isUidExistsInCommercial(commercialDao, uid);
    }

    public static boolean isUidExistsInCrmUtilisateur(CrmUtilisateurDao crmUtilisateurDao, String uid) {
        List<CrmUtilisateur> crmUsers = crmUtilisateurDao.findByProperty("uidUtilisateur", uid);
        return CollectionUtils.isNotEmpty(crmUsers) && crmUsers.get(0) != null;
    }

    public static boolean isUidExistsInCommercial(CommercialDao commercialDao, String uid) {
        List<Commercial> commercials = commercialDao.findByProperty("uidCommercial", uid);
        return CollectionUtils.isNotEmpty(commercials) && commercials.get(0) != null;
    }

    public static boolean isUidExistsInJira(String userName) {
        JiraSoapServiceServiceLocator locator = new JiraSoapServiceServiceLocator();
        locator.setJirasoapserviceV2EndpointAddress(JiraClientConnector.DEFAULT_SOAP_JIRA_URL);
        try {
            JiraSoapService service = locator.getJirasoapserviceV2();
            String token = service.login(JiraClientConnector.DEFAULT_SOAP_JIRA_USER, JiraClientConnector.DEFAULT_SOAP_JIRA_PWD);
            return service.getUser(token, userName) != null;
        } catch (ServiceException e) {
            e.printStackTrace();
        } catch (RemoteAuthenticationException e) {
            e.printStackTrace();
        } catch (RemotePermissionException e) {
            e.printStackTrace();
        } catch (RemoteException e) {
            e.printStackTrace();
        } catch (java.rmi.RemoteException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static String generateUIDLinkeo(DeclarationService declarationService, PeopleDao peopleDao,
                                           CrmUtilisateurDao crmUtilisateurDao, CommercialDao commercialDao,
                                           String rawFirstName, String rawLastName, FormerPeopleDao formerPeopleDao) {
        boolean existUID = true;
        String firstName = cleanUp(rawFirstName);
        String lastName = cleanUp(rawLastName);
        String uid = null;

        // let's try with more letters of firstname
        int index = 2;
        while (existUID && index <= firstName.length()) {
            uid = String.format("%s%s", firstName.substring(0, index), lastName);
            existUID = uidExists(declarationService, peopleDao, crmUtilisateurDao, commercialDao, formerPeopleDao, uid);
            index++;
        }

        // let's try with initial uid and a counter2
        int cmp = 2;
        while (existUID) {
            uid = String.format("%s%s%d", (!firstName.isEmpty() ? firstName.charAt(0) : ""), lastName, cmp);
            existUID = uidExists(declarationService, peopleDao, crmUtilisateurDao, commercialDao, formerPeopleDao, uid);
            cmp++;
        }
        return uid;
    }

    public static String cleanUp(String rawName) {
        // remove unwanted chars
        String res = StringUtils.deleteWhitespace(StringUtils.lowerCase(rawName));
        res = com.linkeo.si.commons.text.StringUtils.removeAccents(res);
        res = com.linkeo.si.commons.text.StringUtils.keepOnlyAlphanumericAndWantedCharsFromString(res, "_");
        return res;
    }

    public static String comingDescriptionTicket(Declaration declaration, ActionService actionService, DeclarationDataBean declarationDataBean) {
//TODO Code Specifique Commercial : à modifier pour prendre en compte les autres jobs
        StringBuilder descrption = new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");

        if (declarationDataBean.getDateBeginLinkeo() != null) {
            descrption.append("Date d'arrivée : *").append(formater.format(declarationDataBean.getDateBeginLinkeo())).append("*");
        }

        descrption.append(" \\\\ \\\\ " + "\n" + "|| Hardware à fournir  ||____Fourni____||\n");
        descrption.append("| ").append("Poste de travail (Nom: ___ S/N: ___)").append(" |  (x)  |\n");
        descrption.append("| ").append("Telephone portable (IMEI: ___ S/N: ___)").append(" |  (x)  |\n");
        descrption.append("\n").append(" \\\\ ");

        List<Action> actions = actionService.findAllActionsOfDeclaration(declaration);

        descrption.append(" \\\\ *Accès* ");

        String done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(MailBoxCreation.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }

        descrption.append("\n" + " \\\\ \n" + "\n" + "|| Optimail-LNK  ||_____Fait_____||\n" + "| Boite perso ").append(declarationDataBean.getLinkeoMail()).append(" |  " + done + "  |\n").append("| Liste service-site |   (x)  |\n").append("\n").append(" \\\\ ");

        if (StringUtils.isNotBlank(declaration.getUidUser())) {
            descrption.append("\n" + " \\\\ \n" + "\n" + "|| LDAP (copier les droits de )  ||_____Fait_____||\n" + "|  uid (").append(declaration.getUidUser()).append(")  |   (/)  |\n");
        } else {
            descrption.append("\n" + " \\\\ \n" + "\n" + "|| LDAP (copier les droits de )  ||_____Fait_____||\n" + "|  uid (___)").append("  |   (x)  |\n");
        }

        done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(LdapJobAssociation.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }
        descrption.append("|  Associer le bon job  |   " + done + "  |\n").append("\n");
        if (StringUtils.isNotBlank(declaration.getUidUser())) {
            descrption.append(" *Informations LDAP* \\\\ \\\\ ");
            descrption.append("http://si-play1.linkeo.com:9000/people?uid=");
            descrption.append(declaration.getUidUser());
            descrption.append(" \\\\ \\\\ ");
        }

        if (declarationDataBean.getTelLinkeo() != null) {
            descrption.append(" \\\\ \n" + "\n" + "|| ORANGE  ||_____Fait_____||\n" + "|  Attribution abonnement voix (Numéro: ").append(declarationDataBean.getTelLinkeo()).append(")  |  (x)  |\n").append("| Test entrant |  (x)  |\n").append("| Test sortant  |  (x)  |\n").append("\n");
        } else {
            descrption.append(" \\\\ \n" + "\n" + "|| ORANGE  ||_____Fait_____||\n" + "|  Attribution abonnement voix (Numéro: ___)").append("  |  (x)  |\n").append("| Test entrant |  (x)  |\n").append("| Test sortant  |  (x)  |\n").append("\n");
        }

        done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(JiraUtilisateurCreation.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }
        if (declaration.getUidUser() != null) {
            descrption.append("\n" + " \\\\ \n" + "\n" + "|| JIRA ||_____Fait_____||\n" + "| Compte créé (").append(declaration.getUidUser()).append(") |  " + done + "  |\n").append("| Mettre dans groupes: \n").append("* Linkeo\n").append("* jira-users\n").append("* Groupe Linkeo |  " + done + "  |\n").append(" \\\\ ");
        } else {
            descrption.append("\n" + " \\\\ \n" + "\n" + "|| JIRA ||_____Fait_____||\n" + "| Compte créé ").append(" |  " + done + "  |\n").append("| Mettre dans groupes: \n").append("* Linkeo\n").append("* jira-users\n").append("* Groupe Linkeo |  (x)  |\n").append(" \\\\ ");
        }

        descrption.append(" \\\\ *Check list* \\\\ \\\\ \n");
        descrption.append(" * (x) Le pc est bien nommé\n");
        descrption.append(" * (x) Le mot de passe admin est bien changé\n");
        descrption.append(" * (x) Le module 3G fonctionne\n");
        descrption.append(" * (x) Thunderbird est configuré avec l'adresse mail du commercial\n");
        descrption.append(" * (x) La signature mail du commercial est bien configurée dans thunderbird\n");
        descrption.append(" * (x) Le dernier patch page jaune est appliqué\n");
        descrption.append(" * (x) L'UID du commercial est bien mis dans le fichier commandepj.properties\n");
        descrption.append(" * (x) L'adresse mail est bien configurée sur le téléphone du commercial\n");
        descrption.append(" * (x) L'adresse mail placée dans les bons groupes dans Optimail\n");
        descrption.append(" * (x) Les accès LDAP fonctionnent correctement avec connexion au CRM et GLPI\n  \\\\ ");

        descrption.append(" \\\\ \\\\ *Veuillez mettre en commentaire visible de Developers les accès complets (mdp - uid - login - messagerie)* \n");
        descrption.append("*Pour finir le ticket merci de renseigner en commentaire les information de OCS et GLPI*\n");
        descrption.append("*Pour OCS merci de modifier le TAG et pareil pour le lieu dans GLPI*");

        return descrption.toString();
    }

    public static String departDescriptionTicket(Declaration declaration, ActionService actionService, DeclarationDataBean declarationDataBean, PeopleDao peopleDao) {
        //TODO Code Specifique Commercial : à modifier pour prendre en compte les autres jobs
        StringBuilder descrption = new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");

        if (declarationDataBean.getDateLeavingLinkeo() != null) {
            descrption.append("Date de départ : *").append(formater.format(declarationDataBean.getDateLeavingLinkeo())).append("*");
        }

        descrption.append(" \\\\ \\\\ " + "\n" + "|| Hardware à récupérer  ||____Fourni____||\n");
        descrption.append("| ").append("Poste de travail (Nom: ___ S/N: ___)").append(" |  (x)  |\n");
        descrption.append("| ").append("Telephone portable (IMEI: ___ S/N: ___)").append(" |  (x)  |\n");
        descrption.append("\n").append(" \\\\ ");

        List<Action> actions = actionService.findAllActionsOfDeclaration(declaration);

        descrption.append(" \\\\ *Accès à résilier* \\\\ ");

        String done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(MailBoxModification.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }

        String forward = "___";
        if (peopleDao != null && declarationDataBean.getUidResponsableOrRemplacant() != null) {
            People people = Utils.ldapGetPeopleByUid(peopleDao, declarationDataBean.getUidResponsableOrRemplacant());
            if (people != null && people.getEmail() != null && !people.getEmail().isEmpty()) {
                forward = people.getEmail();
            }
        }

        //descrption.append("\n" + " \\\\ \n" + "\n" + "|| Optimail-LNK  ||_____Fait_____||\n" + "| Modifier le mot de passe ").append(" |   " + done + "  |\n").append("| Boite perso (forward vers email: " + forward + ") |   " + done + "  |\n").append("| Retirer de tous les groupes, mettre dans le groupe DEPART |   " + done + "  |\n");
        //TODO decommenter la ligne précédente et supprimer la ligne suite quand les services de suppression de groupes et de redirection dans Optimail seront en place
        descrption.append("\n" + " \\\\ \n" + "\n" + "|| Optimail-LNK  ||_____Fait_____||\n" + "| Modifier le mot de passe ").append(" |   " + done + "  |\n").append("| Boite perso (forward vers email: " + forward + ") |   (x)  |\n").append("| Retirer de tous les groupes, mettre dans le groupe DEPART |   (x)  |\n");
        done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(LdapPeopleModification.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }
        descrption.append(" \\\\ \n" + "\n" + "|| LDAP  ||_____Fait_____||\n" + "|  Modifier le mot de passe ").append("  |   " + done + "  |\n").append("| Rajouter l'attribut description, valeur 404 |   " + done + "  |\n");

        done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(LdapJobDeassociation.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }
        descrption.append("|  Désassociation du job  |   " + done + "  |\n").append("\n").append(" \\\\ ");

        descrption.append(" \\\\ \n" + "\n" + "|| ORANGE  ||_____Libéré_____||\n").append("| Libération abonnement voix (Numéro: ___) \n").append("* Nom: - libre -\n").append("* Prénom: - stock-site - |  (x)  |\n");

        done = "(x)";
        for (Action action : actions) {
            if (action.getType().endsWith(JiraUtilisateurModification.class.getName())) {
                if (action.getEtat().equals(Actionstate.DONE.toString())) {
                    done = "(/)";
                } else {
                    done = "(x)";
                }
                break;
            }
        }
        descrption.append(" \\\\ \n" + "\n" + "|| JIRA ||_____Fait_____||\n" + "| Changement de mot de passe ").append(" |  (x)  |\n").append("| Retirer des groupes  |  " + done + "  |\n").append(" \\\\ ");

        descrption.append(" \\\\ \\\\ *Pour finir le ticket merci de renseigner en commentaire les information de OCS et GLPI* \n");
        descrption.append("*Pour OCS merci de modifier le TAG et pareil pour le lieu dans GLPI*");

        return descrption.toString();
    }

    public static boolean sendEmail(String from, String to, String subject, String msgBody) {
        return sendEmail(from, to, ListUtils.EMPTY_LIST, subject, msgBody);
    }

    public static boolean sendEmail(String from, String to, List<String> ccList, String subject, String msgBody) {
        Properties props = new Properties();
        props.setProperty("mail.smtp.host", "smtp.linkeo.com");
        String heloMail = CoreUtils.isEnvProd() ? GestusrConstants.HELO_MAIL_PROD : GestusrConstants.HELO_MAIL_IT;
        to = !CoreUtils.isEnvProd() ? GestusrConstants.EMAIL_DEV : to;
        props.setProperty("mail.smtp.localhost", heloMail);
        Session session = Session.getDefaultInstance(props, null);
        MimeMessage msg;
        try {
            msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            if (ccList != null && !ccList.isEmpty()) {
                for (String cc : ccList) {
                    msg.addRecipient(Message.RecipientType.CC, new InternetAddress(cc));
                }
            }
            msg.setSubject(subject, "UTF-8");
            if (msgBody.endsWith("</html>")) {
                msg.setContent(msgBody, "text/html");
            } else {
                msg.setText(msgBody, "UTF-8");
            }
            Transport.send(msg);
            logger.info("Send Mail: success to " + to + " : Success");
            return true;
        } catch (MessagingException e) {
            logger.error("Error while sending email to " + to + ": " + e.getMessage());
            return false;
        }
    }

    public static HashMap<String, String> generateMessageArriveeBodyToRH(DeclarationDataBean declarationDataBean, JobService jobService, ZoneDao zoneDao, PaysDao paysDao) {
        HashMap<String, String> messageArriveeRH = new HashMap<String, String>();
        String langueCommunication = getLangueCommunicationPays(paysDao, declarationDataBean.getPays());
        if (StringUtils.isNotEmpty(langueCommunication)) {
            Job job = jobService.findByName(declarationDataBean.getJob());
            String zoneUser = EMPTY_VALUES;
            try {
                Integer idZone = Integer.valueOf(declarationDataBean.getZone());
                Zone zone = zoneDao.findById(idZone);
                zoneUser = zone.getNomZone();
            } catch (Exception ignored) {
            }
            SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");
            String msgBody = String.format(MailTemplate.valueOf(MAIL_REGISTRATION_PREFIX.concat(langueCommunication)).msgBody(), declarationDataBean.getFirstName(), declarationDataBean.getLastName(), job.getLabelJob(), declarationDataBean.getAddress(),
                    declarationDataBean.getZip(), declarationDataBean.getCity(), declarationDataBean.getPersonalTel(), declarationDataBean.getPersonalMail(), declarationDataBean.getLinkeoMail(), zoneUser,
                    formater.format(declarationDataBean.getDateBeginLinkeo()));
            messageArriveeRH.put("subject", MailTemplate.valueOf(MAIL_REGISTRATION_PREFIX.concat(langueCommunication)).subject());
            messageArriveeRH.put("body", msgBody);
        }
        return messageArriveeRH;
    }

    public static HashMap<String, String> generateMessageDepartBodyToSupport(String langueCommunication, String firstName, String lastName, String agenceCommercial, Date dateDepart) {
        String formattedDate = DateUtils.formatDate(dateDepart);
        HashMap<String, String> messageDepart = new HashMap<String, String>();
        if (StringUtils.isNotEmpty(langueCommunication)) {
            String msgBody = String.format(MailTemplate.valueOf(MAIL_DEPARTURE_PREFIX.concat(langueCommunication)).msgBody(), firstName, lastName, agenceCommercial, formattedDate);
            messageDepart.put("subject", MailTemplate.valueOf(MAIL_DEPARTURE_PREFIX.concat(langueCommunication)).subject());
            messageDepart.put("body", msgBody);
        }
        return messageDepart;
    }

    public static HashMap<String, String> generateMessageArriveeToManager(String langueCommunication, String firstName, String lastName, String uid, String password) {
        HashMap<String, String> messageArrivee = new HashMap<String, String>();
        if (StringUtils.isNotEmpty(langueCommunication)) {
            String msgBody = String.format(MailTemplate.valueOf(MAIL_ARRIVAL_PREFIX.concat(langueCommunication)).msgBody(), firstName, lastName, uid, password);
            messageArrivee.put("subject", MailTemplate.valueOf(MAIL_ARRIVAL_PREFIX.concat(langueCommunication)).subject());
            messageArrivee.put("body", msgBody);
        }
        return messageArrivee;
    }

    public static HashMap<String, String> generateMessageArriveeBodyToSupportForGroups(String firstName, String lastName, String email) {
        HashMap<String, String> messageArriveeForGroups = new HashMap<String, String>();
        String msgBody = String.format(MailTemplate.MAIL_GROUP_ZIMBRA_ASSOC.msgBody(), firstName, lastName, email);
        messageArriveeForGroups.put("subject", MailTemplate.MAIL_GROUP_ZIMBRA_ASSOC.subject());
        messageArriveeForGroups.put("body", msgBody);
        return messageArriveeForGroups;
    }

    public static HashMap<String, String> generateMessageDepartBodyToSupportForGroups(String firstName, String lastName, String email) {
        HashMap<String, String> messageDepartGroups = new HashMap<String, String>();
        String msgBody = String.format(MailTemplate.MAIL_GROUP_ZIMBRA_DESASSOC.msgBody(), firstName, lastName);
        messageDepartGroups.put("subject", MailTemplate.MAIL_GROUP_ZIMBRA_DESASSOC.subject());
        messageDepartGroups.put("body", msgBody);
        return messageDepartGroups;
    }

    public static HashMap<String, String> generateMessageUpdateUserBodyToSupport(String firstName, String lastName) {
        HashMap<String, String> messageModificationEffective = new HashMap<String, String>();
        String msgBody = String.format(MailTemplate.MAIL_UPDATE_EFFECTIVE.msgBody(), firstName, lastName);
        messageModificationEffective.put("subject", MailTemplate.MAIL_UPDATE_EFFECTIVE.subject());
        messageModificationEffective.put("body", msgBody);
        return messageModificationEffective;
    }

    public static HashMap<String, String> generateMessageDeclarationsValidationBodyToSupport() {
        HashMap<String, String> messageDeclarationsValidation = new HashMap<String, String>();
        String msgBody = String.format(MailTemplate.MAIL_ARRIVAL_STANDBY.msgBody(), !CoreUtils.isEnvProd() ? GestusrConstants.URl_APP_DEV : GestusrConstants.URl_APP_PROD);
        messageDeclarationsValidation.put("subject", MailTemplate.MAIL_ARRIVAL_STANDBY.subject());
        messageDeclarationsValidation.put("body", msgBody);
        return messageDeclarationsValidation;
    }

    public static HashMap<String, String> generateMessageAccessListForUser(People ldapUser, User optimailUser, PaysDao paysDao, String pays) {
        HashMap<String, String> messageAccesList = new HashMap<String, String>();
        if (ldapUser == null)
            return null;
        return getMessageAccessList(ldapUser, optimailUser, paysDao, pays, messageAccesList);
    }
    public static HashMap<String, String> getMessageAccessList(People ldapUser, User optimailUser, PaysDao paysDao, String pays, HashMap<String, String> messageAccesList) {
        String subject;
        String additionnalBody;
        String msgBody;
        if (StringUtils.isNotEmpty(pays)) {
            String langueCommunication = getLangueCommunicationPays(paysDao, pays);
            String templateName = MAIL_SENDING_ACCESS_PREFIX.concat(langueCommunication);
            additionnalBody = MailTemplate.valueOf(templateName.concat("_" + pays)).msgBody();
            subject = MailTemplate.valueOf(templateName).subject();
            if (optimailUser != null) {
                msgBody = String.format(MailTemplate.valueOf(templateName).msgBody(), ldapUser.getLastName(),
                        ldapUser.getFirstName(), optimailUser.getAddress(), ldapUser.getUid(), ldapUser.getUserpassword(), optimailUser.getLogin(),
                        optimailUser.getPassword(), additionnalBody);
            } else {
                msgBody = String.format(MailTemplate.valueOf(templateName).msgBody(), ldapUser.getLastName(),
                        ldapUser.getFirstName(), null, ldapUser.getUid(), ldapUser.getUserpassword(), ldapUser.getEmail(),
                        ldapUser.getUserpassword(), additionnalBody);
            }
            messageAccesList.put("subject", subject);
            messageAccesList.put("body", msgBody);
        }
        return messageAccesList;
    }

    public static String generateMessageVacationForUser(String firstName, String lastName, People responsableUser, String langueCommunication) {
        String msgBody = "";
        if (StringUtils.isNotEmpty(langueCommunication)) {
            msgBody = String.format(MailTemplate.valueOf(MAIL_VACATION_WITHOUT_RSP_PREFIX.concat(langueCommunication)).msgBody(), firstName, lastName);
            if (responsableUser != null && responsableUser.isActive()) {
                String phoneNumberResp = responsableUser.getTelephoneNumber();
                if (StringUtils.isBlank(phoneNumberResp) || StringUtils.equalsIgnoreCase(phoneNumberResp, "null")) {
                    phoneNumberResp = PHONE_NUMBER_LINKEO;
                }
                msgBody = String.format(MailTemplate.valueOf(MAIL_VACATION_WITH_RSP_PREFIX.concat(langueCommunication)).msgBody(), firstName, lastName, responsableUser.getFirstName(),
                        responsableUser.getLastName(), phoneNumberResp, responsableUser.getEmail());
            }
        }
        return msgBody;
    }

    public static String createTicketArrivee(JiraClientConnector jiraClientConnector, Declaration declaration, Zone zone, Bureau bureau, Organisation organisation, ActionService actionService) {
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
        String summaryMasterTicket = "";
        String summarySubTask = "";
        if (zone != null && organisation != null) {
            String orga = organisation.getNomOrganisation().toUpperCase();
            String nomZone = zone.getNomZone();
            if (orga.equalsIgnoreCase("home")) {
                nomZone = ZoneAbbreviation.getFromName(nomZone).toString();
            }
            String nomBureau = "";
            if (orga.equalsIgnoreCase("france") && bureau != null) {
                nomBureau = " - " + bureau.getNomBureau() + " ";
            }
            summaryMasterTicket = "Commercial " + orga + " - " + nomZone + " " + nomBureau + ": " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            summarySubTask = "Arrivée : " + summaryMasterTicket;
        } else {
            summaryMasterTicket = "Commercial " + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            summarySubTask = "Arrivée : " + summaryMasterTicket;
        }
        String description = comingDescriptionTicket(declaration, actionService, declarationDataBean);
        return createTicket(jiraClientConnector, declaration, summaryMasterTicket, summarySubTask, description);
    }

    public static String createTicketDepart(JiraClientConnector jiraClientConnector, Declaration declaration, Zone zone, Bureau bureau, Organisation organisation, ActionService actionService) {
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
        String summaryMasterTicket = "";
        String summarySubTask = "";
        if (zone != null && organisation != null) {
            String orga = organisation.getNomOrganisation().toUpperCase();
            String nomZone = zone.getNomZone();
            if (orga.equalsIgnoreCase("home")) {
                nomZone = ZoneAbbreviation.getFromName(nomZone).toString();
            }
            String nomBureau = "";
            if (orga.equalsIgnoreCase("france") && bureau != null) {
                nomBureau = " - " + bureau.getNomBureau() + " ";
            }
            summaryMasterTicket = "Commercial " + orga + " - " + nomZone + " " + nomBureau + ": " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            summarySubTask = "Départ : " + summaryMasterTicket;
        } else {
            summaryMasterTicket = "Commercial " + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            summarySubTask = "Départ : " + summaryMasterTicket;
        }
        String description = departDescriptionTicket(declaration, actionService, declarationDataBean, null);
        return createTicket(jiraClientConnector, declaration, summaryMasterTicket, summarySubTask, description);
    }

    public static String createTicket(JiraClientConnector jiraClientConnector, Declaration declaration, String summaryMasterTicket, String summarySubTask, String description) {
        String ticketKey = null;
        try {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            Date dueDate;
            if (declarationDataBean.getDateLeavingLinkeo() != null) {
                dueDate = declarationDataBean.getDateLeavingLinkeo();
            } else if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                dueDate = declarationDataBean.getDateOfarrivalParisTraining();
            } else {
                dueDate = declarationDataBean.getDateBeginLinkeo();
            }
            JiraService jiraService = new JiraService();
            ticketKey = jiraService.createTicket(jiraClientConnector, summaryMasterTicket, summarySubTask, description, dueDate);
            logger.info("Ticket created with key " + ticketKey);
            declaration.setJiraTicket(ticketKey);
        } catch (Exception e) {
            logger.error("Error while calling the webservice of ticket creation", e);
        }
        return ticketKey;
    }

    public static void updateDescriptionOfTicket(Declaration declaration, ActionService actionService, PeopleDao peopleDao, JiraClientConnector clientConnector) {
        try {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            String description;
            String pwd = null;
            if (declarationDataBean.getDateLeavingLinkeo() != null) {
                description = departDescriptionTicket(declaration, actionService, declarationDataBean, peopleDao);
            } else {
                description = comingDescriptionTicket(declaration, actionService, declarationDataBean);
                pwd = decrypt(declarationDataBean.getPassword());
            }
            JiraService jiraService = new JiraService();
            JSONObject resultExecuteService = jiraService.updateTicket(declaration.getJiraTicket(), description);
            String res = resultExecuteService.get("result").toString();
            String ticketKey = resultExecuteService.get("message").toString();
            if (StringUtils.equalsIgnoreCase(res, "true")) {
                logger.info("Ticket updated with key " + ticketKey);
                declaration.setJiraTicket(ticketKey);

                if (clientConnector.getIssueCommentsList(ticketKey).isEmpty() && pwd != null) {
                    clientConnector.createIssueComment(ticketKey, "Mot de passe LDAP : " + pwd, "Team Support");
                }
            } else {
                logger.error("Error while updated Ticket " + ticketKey);
            }
            logger.info("le resultat d'execution de webservice est " + res);

        } catch (Exception e) {
            logger.error("Error while calling the webservice of ticket update", e);
        }
    }

    public static List<Jobs> getJobsForUser(LdapTemplate ldapTemplate, String member) {
        AndFilter filter = new AndFilter();
        filter.and(new EqualsFilter("objectclass", "groupOfNames"));
        filter.and(new LikeFilter("member", member));
        return ldapTemplate.search("", filter.encode(), new JobsAttributMapper());
    }

    public static String getCnForSeveralJobs(List<Jobs> jobs) {
        StringBuffer cn = new StringBuffer();
        if (CollectionUtils.isEmpty(jobs))
            return "";

        for (Jobs job : jobs) {
            cn.append(job.getCn());
            cn.append(",");
        }
        cn.setLength(cn.length() != 0 ? cn.length() - 1 : 0);
        return cn.toString();
    }

    public static String ldapRemoveMember(LdapTemplate ldapTemplate, List<Jobs> jobs, String buildFullDn) {
        assert jobs != null;

        StringBuilder reportMessage = new StringBuilder();
        try {
            // enlever espace car le test if ci-dessous ne marcherait pas
            if (CollectionUtils.isNotEmpty(jobs)) {
                for (Jobs job : jobs) {
                    Name dn = buildDnForJobs(job.getCn());
                    String fullDn = StringUtils.replace(buildFullDn, " ", "");
                    if (job.getMembers().contains(fullDn)) {
                        ModificationItem member[] = new ModificationItem[1];
                        member[0] = new ModificationItem(DirContext.REMOVE_ATTRIBUTE, new BasicAttribute("member", "" + buildFullDn));
                        ldapTemplate.modifyAttributes(dn, member);
                        logger.info("Remove from job " + job.getCn());
                        reportMessage.append(" - success / remove as member of job " + job.getCn());
                    } else {
                        logger.info("- User not found in job " + job.getCn());
                        reportMessage.append("- User not found in job " + job.getCn());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error when executing removeMember " + buildFullDn + " from Ldap job ", e);
        }
        return reportMessage.toString();
    }

    public static String ldapAddMember(LdapTemplate ldapTemplate, List<Jobs> jobs, Name fullDn) {
        // Possibilité d'avoir plusieurs job
        assert jobs != null;
        StringBuilder reportMessage = new StringBuilder();
        if (CollectionUtils.isNotEmpty(jobs)) {
            for (Jobs job : jobs) {
                Name dn = buildDnForJobs(job.getCn());
                // enlever espace car le test if ci-dessous ne marcherait pas
                String buildFullDn = StringUtils.replace(fullDn.toString(), " ", "");
                try {
                    ModificationItem[] member = new ModificationItem[]{new ModificationItem(DirContext.ADD_ATTRIBUTE, new BasicAttribute("member", "" + buildFullDn))};
                    ldapTemplate.modifyAttributes(dn, member);
                    reportMessage.append(" - success / add as member of job " + job.getCn());
                } catch (Exception ignored) {
                    logger.info(fullDn + "Executing ldapAddMember: is already member of Ldap job " + job.getCn());
                }
                reportMessage.append("\n");
            }
        }
        return reportMessage.toString();
    }

    private static Name buildDnForJobs(String cn) {
        DistinguishedName dn = new DistinguishedName();
        dn.add("ou", "Jobs");
        dn.add("cn", cn);
        return dn;
    }

    public static boolean isDepartDeclaration(Declaration declaration) {
        switch (TypeDeclaration.valueOf(declaration.getType())) {
            case UPDATE:
                Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                return (declarationDataBean.getDateLeavingLinkeo() != null);
            case CREATE:
            default:
                return false;
        }
    }

    public static boolean isAddDeclaration(Declaration declaration) {
        switch (TypeDeclaration.valueOf(declaration.getType())) {
            case CREATE:
                return true;
            case UPDATE:
            default:
                return false;
        }
    }

    /**
     * Vérifie si l'uid existe au moins dans un des services cités Ldap, Jira, CrmUtilisateur, CrmCommercial
     * si oui renvoyer le nom du service
     *
     * @param uid
     * @param declarationService
     * @param peopleDao
     * @param crmUtilisateurDao
     * @param commercialDao
     * @param formerPeopleDao
     * @return
     */
    public static String uidExistsInService(String uid, DeclarationService declarationService, PeopleDao peopleDao, CrmUtilisateurDao crmUtilisateurDao, CommercialDao commercialDao, FormerPeopleDao formerPeopleDao) {
        if (isUidExistsInFormerLDAP(formerPeopleDao, uid))
            return SERVICE_LDAP_FORMER;
        if (isUidExistsInLDAP(peopleDao, uid))
            return SERVICE_LDAP;
        if (isUidExistsInJira(uid))
            return SERVICE_JIRA;
        if (isUidExistsInPendingDeclaration(declarationService, uid))
            return SERVICE_DECLARATION;
        if (isUidExistsInCrmUtilisateur(crmUtilisateurDao, uid))
            return SERVICE_CRM_USER;
        if (isUidExistsInCommercial(commercialDao, uid))
            return SERVICE_CRM_COMMERCIAL;
        return null;
    }

    public static String emailWithLoginExistsInService(String login, DeclarationService declarationService) {
        if (isEmailWithLoginExistsInPendingDeclaration(declarationService, login))
            return SERVICE_DECLARATION;
        return null;
    }

    public static List<Jobs> ldapFindJob(JobsDao jobsDao, JobService jobService, LdapMembersService ldapMembersService, String jobName, int idZone) {
        Job job = jobService.findByName(jobName);
        if (job == null) {
            logger.error("execute ldapFindJob job " + jobName + " not in JobsList");
            return null;
        }
        return ldapFindJob(jobsDao, ldapMembersService, job, idZone);
    }

    public static boolean jobExistInLDAP(JobsDao jobsDao, String jobTitle) {
        if (StringUtils.isBlank(jobTitle))
            return false;
        try {
            Jobs jobFound = jobsDao.findByPrimaryKey(jobTitle);
            if (jobFound != null) {
                return true;
            }
        } catch (NameNotFoundException ne) {
            logger.warn("The job cannot be found in LDAP: " + jobTitle);
        }
        return false;
    }

    public static List<Jobs> ldapFindJob(JobsDao jobsDao, LdapMembersService ldapMembersService, Job job, int idZone) {
        List<Jobs> jobs = new ArrayList<Jobs>();
        try {
            // Job principal de l'utilisateur
            Jobs mainJob = jobsDao.findByPrimaryKey(job.getIntituleJobLdap());
            if (mainJob != null) {
                jobs.add(mainJob);
            }

            // Autre jobs associée au job principal
            StringBuilder ldapMemberList = new StringBuilder();
            if (StringUtils.isNotBlank(job.getJobMemberLdap())) {
                ldapMemberList.append(job.getJobMemberLdap());
                ldapMemberList.append(",");
            }
            if (idZone > 0) {
                LdapMembers ldapMembers = ldapMembersService.findByJobAndZone(job.getIdJob(), idZone);
                if (ldapMembers != null && StringUtils.isNotBlank(ldapMembers.getJobMemberLdap())) {
                    ldapMemberList.append(ldapMembers.getJobMemberLdap());
                }
            }
            String ldapMember = ldapMemberList.toString();
            if (StringUtils.isNotBlank(ldapMember)) {
                String[] jobList = ldapMember.split(",");
                for (String jb : jobList) {
                    Jobs otherJob = jobsDao.findByPrimaryKey(jb);
                    if (otherJob != null) {
                        jobs.add(otherJob);
                    }
                }
            }
        } catch (NameNotFoundException ne) {
            logger.warn("Error while calling ldapFindJob with JobsList.enum LdapId: " + job.getIntituleJobLdap());
        } catch (Exception e) {
            logger.error("Error while calling ldapFindJob with JobsList.enum LdapId: " + job.getIntituleJobLdap(), e);
        }
        return jobs;
    }

    private static class JobsAttributMapper implements AttributesMapper {
        private JobsAttributMapper() {
        }

        public Jobs mapFromAttributes(Attributes attrs) throws NamingException {
            Jobs j = new Jobs();
            j.setMembers(attrs.get("member").getAll());
            j.setOu(attrs.get("ou").getAll());
            j.setCn(attrs.get("cn").get().toString());
            return j;
        }
    }

    private enum ZoneAbbreviation {
        AUTRE,
        NO,
        SO,
        NE,
        SE,
        IDF,
        ARC;

        public static ZoneAbbreviation getFromName(String zoneName) {
            switch (zoneName.toLowerCase()) {
                case "ouest":
                    return NO;
                case "sud-ouest":
                    return SO;
                case "nord-est":
                    return NE;
                case "sud-est":
                    return SE;
                case "ile-de-france":
                    return IDF;
                case "arc-méditerrannée":
                    return ARC;
                case "autre":
                default:
                    return AUTRE;
            }
        }
    }

    public static boolean isAnyOf(String src, String... strings) {
        if (src == null || strings == null) {
            return false;
        }

        for (String string : strings) {
            if (src.equalsIgnoreCase(string)) {
                return true;
            }
        }
        return false;
    }

    public static String getLangueCommunicationPays(PaysDao paysDao, String codeAlpha) {
        if (StringUtils.isNotEmpty(codeAlpha) && !StringUtils.equalsIgnoreCase(codeAlpha, "MU")) {
            Pays pays = paysDao.findByCodeAlpha(codeAlpha);
            return pays.getLangueOfficielle().toUpperCase();
        }
        // default fr
        return "FR";
    }

    public static String generatePasswordFromDeparture() {
        StringBuilder pwdBuilder = new StringBuilder();
        pwdBuilder.append(PWD_DEPARTURE_PREFIX);
        pwdBuilder.append("-");
        pwdBuilder.append(DateUtils.formatDate(new Date(), "yyyyMMdd"));
        pwdBuilder.append("-");
        pwdBuilder.append(generatePassword());
        return pwdBuilder.toString();
    }

    public static DeclarationDataBean convertToDeclarationBean(JSONObject actionDataDeclaration) {
        ObjectMapper mapper = new ObjectMapper();
        DeclarationDataBean declarationDataBean = null;
        try {
            declarationDataBean = mapper.readValue(actionDataDeclaration.toString(), DeclarationDataBean.class);
        } catch (IOException exception) {
            logger.error("Process to convert Json data to object => DeclarationDataBean is failed: " + exception.getMessage());
        }
        return declarationDataBean;
    }

    public static String hashPassword(String password) {
        MessageDigest messageDigest = null;
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] hashedBytes = messageDigest.digest(password.getBytes());
        String base64Hashed = Base64.encode(hashedBytes).toUpperCase();
        StringBuilder alphanumericHashed = new StringBuilder();
        for (char c : base64Hashed.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                alphanumericHashed.append(c);
            }
            if (alphanumericHashed.length() == 32) {
                break;
            }
        }
        while (alphanumericHashed.length() < 32) {
            alphanumericHashed.append('0');
        }
        return alphanumericHashed.toString().trim();
    }

    public static String hashPasswordSHA1(String password) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        String hashedPassword = DatatypeConverter.printBase64Binary(hashBytes);
        return "{SHA}" + hashedPassword;
    }

    public static String findSambaPrimaryGroupSID(DeclarationService declarationService, People people, FormerPeopleDao formerPeopleDao, String jobName) {
        final long START_ID = 3200L;
        final long END_ID = 3500L;
        String sambaPrimaryGroupSID = "";

        for (Long idDeclaration = START_ID; idDeclaration < END_ID; idDeclaration++) {
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                logger.info("Declaration with id " + idDeclaration + " not found.");
                continue;
            }

            JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
            String jobFromDataBean = JsonDataBeanUtils.getDataBeanJob(jsonObject);

            if (!jobFromDataBean.equals(jobName)) {
                continue;
            }

            People foundPeople = ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());

            if (foundPeople == null) {
                continue;
            }

            sambaPrimaryGroupSID = foundPeople.getSambaPrimaryGroupSID();

            logger.info("Found people: " + foundPeople + ", sambaPrimaryGroupSID: " + sambaPrimaryGroupSID);

            if (StringUtils.isNotBlank(sambaPrimaryGroupSID)) {
                people.setSambaPrimaryGroupSID(sambaPrimaryGroupSID);
                logger.info("sambaPrimaryGroupSID added");
                break;
            }
        }

        return sambaPrimaryGroupSID;
    }

    public String SearchPwd(String donnees) {

        JSONObject jsonObject = new JSONObject();
        JSONObject jsonObj = JSONObject.fromObject(donnees);
        String decryptedPwd = jsonObj.getString("password");
        if (StringUtils.isBlank(decryptedPwd) || decryptedPwd == null)
            return null;
        decryptedPwd = Utils.decrypt(decryptedPwd.trim());

        return decryptedPwd;
    }

    public static String makeUidNumberFromLdap(PeopleDao peopleDao) {
        long max = 0;
        long uidNumber = 0;
        List<People> peopleList = peopleDao.getAllPersons().subList(7200, 7240);
        for (People p : peopleList) {
            if (p == null) continue;
            if (p.getUidNumber() == null) continue;
            uidNumber = Long.parseLong(p.getUidNumber());
            if (uidNumber > max) {
                max = uidNumber;
            }
        }
        uidNumber = max++;
        return Long.toString(uidNumber);
    }

    public static String makeSambaSID(String sidServer, String uidNumber) {
        if (StringUtils.isBlank(sidServer) && StringUtils.isBlank(uidNumber.trim()))
            return null;
        long uidNumberLong = (Long.parseLong(uidNumber) * 2) + 1000;
        return (sidServer + Long.toString(uidNumberLong)).trim();
    }

    public static String makeSambaPrimaryGroupSID(String sidServer, String gidNumber) {
        if (StringUtils.isBlank(sidServer) && StringUtils.isBlank(gidNumber.trim()))
            return null;
        long gidNumberLong = (Long.parseLong(gidNumber) * 2) + 1001;
        return (sidServer + Long.toString(gidNumberLong)).trim();
    }

    public static String addAttributDonnees(String donnees, String key, String value) {
        JSONObject jsonObject = addAttribute(JSONObject.fromObject(donnees), key, value);
        return jsonObject.toString();
    }

    public static JSONObject addAttribute(JSONObject jsonObject, String key, Object value) {
        jsonObject.put(key, value);
        return jsonObject;
    }

    public static String uidNumberFromRecentPeople(PeopleDao pdao,
                                                   DeclarationService declarationService,
                                                   Declaration declaration,
                                                   long idDeclaration) {
        int i = 1;
        while (true) {
            long idDeclarationDec = idDeclaration - i;
            declaration = declarationService.findDeclarationByIdCreate(idDeclarationDec);

            if (declaration == null || StringUtils.isBlank(declaration.getUidUser())) {
                i++;
                continue;
            }
            People people;
            try {
                people = pdao.findByUid(declaration.getUidUser());
            } catch (Exception e) {
                i++;
                continue;
            }

            if (people != null) {
                String uidNumber = people.getUidNumber();
                if (StringUtils.isNotBlank(uidNumber)) {
                    uidNumber = Long.toString(Long.parseLong(uidNumber) + 1);
                    logger.info("uidNumberFromLdap: " + uidNumber);
                    return uidNumber;
                }
            }
            i++;
        }
    }


    public static String getCrmRolesFromJobs(List<Jobs> jobs) {
        List<String> roles = new ArrayList<>();
        for (Jobs job : jobs) {
//          logger.info("JobOu="+job.getOu().toString());
            if (!job.getOu().toString().contains("CRM")) {
                continue;
            }
            roles.add(job.getOu().toString());
        }
        StringBuilder crmRoles = new StringBuilder();
        Pattern pattern = Pattern.compile("CRM_[A-Z_]+");
        Matcher matcher = pattern.matcher(roles.toString());
        while (matcher.find()) {
            if (crmRoles.length() > 0) {
                crmRoles.append(", ");
            }
            crmRoles.append(matcher.group());
        }
        return crmRoles.toString();
    }

    public static String makeDomainFromEnv(boolean isEnvPrd, String w) {
        if (!isEnvPrd) {
            if (w.contains("@linkeo.com")) {
                w = w.replace("@linkeo.com", "@testlinkeo.com");
            } else {
                w = w.concat("@testlinkeo.com");
            }
        }
        return w;
    }

    public static boolean verifyMail(String... mail) {
        for (String m : mail) {
            if (StringUtils.isBlank(m) || !m.contains("@"))
                return false;
        }
        return true;
    }

    public static String getNameFromMail(String emailToGetUid) {
        try {
            int atIndex = emailToGetUid.indexOf('@');
            if (atIndex != -1) {
                emailToGetUid = emailToGetUid.substring(0, atIndex);
            }
            return emailToGetUid;
        } catch (Exception e) {
            logger.info("Cannot getZimbraUid from " + emailToGetUid);
            return null;
        }
    }

    public static JSONObject changeDateFormat(JSONObject jsonObject) {
        String jsonToString = jsonObject.toString();

        Map<String, String> timeZoneMap = new HashMap<>();
        // EAT (East Africa Time)
        timeZoneMap.put("EAT", "+0300");

        //CET (Central European Time) pour l'Europe et la Tunisie
        timeZoneMap.put("CET", "+0100");
        timeZoneMap.put("CEST", "+0200"); // Central European Summer Time (Europe)

        //Tunisie (généralement CET sans DST)
        timeZoneMap.put("TNT", "+0100"); // Tunisia Time (custom)

        //États-Unis et le Canada
        timeZoneMap.put("EST", "-0500"); // Eastern Standard Time
        timeZoneMap.put("EDT", "-0400"); // Eastern Daylight Time
        timeZoneMap.put("CST", "-0600"); // Central Standard Time
        timeZoneMap.put("CDT", "-0500"); // Central Daylight Time
        timeZoneMap.put("MST", "-0700"); // Mountain Standard Time
        timeZoneMap.put("MDT", "-0600"); // Mountain Daylight Time
        timeZoneMap.put("PST", "-0800"); // Pacific Standard Time
        timeZoneMap.put("PDT", "-0700"); // Pacific Daylight Time
        timeZoneMap.put("AKST", "-0900"); // Alaska Standard Time
        timeZoneMap.put("AKDT", "-0800"); // Alaska Daylight Time
        timeZoneMap.put("HST", "-1000"); // Hawaii Standard Time (pas d'heure d'été)

        //MUT (Mauritius Time)
        timeZoneMap.put("MUT", "+0400");

        // AEST (Australian Eastern Standard Time)
        timeZoneMap.put("AEST", "+1000");
        timeZoneMap.put("AEDT", "+1100"); // Australian Eastern Daylight Time

        // UTC (Coordinated Universal Time)
        timeZoneMap.put("UTC", "+0000");
        timeZoneMap.put("GMT", "+0000"); // Greenwich Mean Time
        timeZoneMap.put("BST", "+0100"); // British Summer Time

        for (Map.Entry<String, String> entry : timeZoneMap.entrySet()) {
            if (jsonToString.contains(":00" + entry.getKey())) {
                jsonToString = jsonToString.replace(entry.getKey(), entry.getValue());
                break;
            }
        }

        jsonToString = jsonToString.replaceAll("(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2})(?![+-]\\d{4}|Z)", "$1+0000");

        return JSONObject.fromObject(jsonToString);
    }

    public static String hashPassword(String password) {
        MessageDigest messageDigest = null;
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] hashedBytes = messageDigest.digest(password.getBytes());
        String base64Hashed = Base64.encode(hashedBytes).toUpperCase();
        StringBuilder alphanumericHashed = new StringBuilder();
        for (char c : base64Hashed.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                alphanumericHashed.append(c);
            }
            if (alphanumericHashed.length() == 32) {
                break;
            }
        }
        while (alphanumericHashed.length() < 32) {
            alphanumericHashed.append('0');
        }
        return alphanumericHashed.toString().trim();
    }

    public static String findSambaPrimaryGroupSID(DeclarationService declarationService, People people, FormerPeopleDao formerPeopleDao, String jobName) {
        final long START_ID = 3200L;
        final long END_ID = 3500L;
        String sambaPrimaryGroupSID = "";

        for (Long idDeclaration = START_ID; idDeclaration < END_ID; idDeclaration++) {
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                logger.info("Declaration with id " + idDeclaration + " not found.");
                continue;
            }

            JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
            String jobFromDataBean = JsonDataBeanUtils.getDataBeanJob(jsonObject);

            if (!jobFromDataBean.equals(jobName)) {
                continue;
            }

            People foundPeople = ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());

            if (foundPeople == null) {
                continue;
            }

            sambaPrimaryGroupSID = foundPeople.getSambaPrimaryGroupSID();

            logger.info("Found people: " + foundPeople + ", sambaPrimaryGroupSID: " + sambaPrimaryGroupSID);

            if (StringUtils.isNotBlank(sambaPrimaryGroupSID)) {
                people.setSambaPrimaryGroupSID(sambaPrimaryGroupSID);
                logger.info("sambaPrimaryGroupSID added");
                break;
            }
        }

        return sambaPrimaryGroupSID;
    }

    public String SearchPwd(String donnees) {

        JSONObject jsonObject = new JSONObject();
        JSONObject jsonObj = JSONObject.fromObject(donnees);
        String decryptedPwd = jsonObj.getString("password");
        if (StringUtils.isBlank(decryptedPwd) || decryptedPwd == null)
            return null;
        decryptedPwd = Utils.decrypt(decryptedPwd.trim());

        return decryptedPwd;
    }

    public static String makeUidNumberFromLdap(PeopleDao peopleDao) {
        long max = 0;
        long uidNumber = 0;
        List<People> peopleList = peopleDao.getAllPersons().subList(7200, 7240);
        for (People p : peopleList) {
            if (p == null) continue;
            if (p.getUidNumber() == null) continue;
            uidNumber = Long.parseLong(p.getUidNumber());
            if (uidNumber > max) {
                max = uidNumber;
            }
        }
        uidNumber = max++;
        return Long.toString(uidNumber);
    }

    public static String makeSambaSID(String sidServer, String uidNumber) {
        if (StringUtils.isBlank(sidServer) && StringUtils.isBlank(uidNumber.trim()))
            return null;
        long uidNumberLong = (Long.parseLong(uidNumber) * 2) + 1000;
        return (sidServer + Long.toString(uidNumberLong)).trim();
    }

    public static String makeSambaPrimaryGroupSID(String sidServer, String gidNumber) {
        if (StringUtils.isBlank(sidServer) && StringUtils.isBlank(gidNumber.trim()))
            return null;
        long gidNumberLong = (Long.parseLong(gidNumber) * 2) + 1001;
        return (sidServer + Long.toString(gidNumberLong)).trim();
    }

    public static String addAttributDonnees(String donnees, String key, String value) {
        JSONObject jsonObject = addAttribute(JSONObject.fromObject(donnees), key, value);
        return jsonObject.toString();
    }

    public static JSONObject addAttribute(JSONObject jsonObject, String key, Object value) {
        jsonObject.put(key, value);
        return jsonObject;
    }

    public static String uidNumberFromRecentPeople(PeopleDao pdao,
                                                   DeclarationService declarationService,
                                                   Declaration declaration,
                                                   long idDeclaration) {
        String uidNumber = "";
        int i = 1;
        while (StringUtils.isBlank(uidNumber) || uidNumber == null) {
            long idDeclarationDec = idDeclaration - i;
            declaration = declarationService.findDeclarationByIdCreate(idDeclarationDec);
            if (declaration == null || declaration.getUidUser() == null) {
                i++;
                continue;
            }
            People people;
            try {
                people = pdao.findByUid(declaration.getUidUser());
            } catch (Exception e) {
                i++;
                continue;
            }
            if (people == null || StringUtils.isBlank(people.getUidNumber()) || people.getUidNumber() == null || "0".equals(people.getUidNumber())) {
                i++;
                continue;
            }
            uidNumber = Long.toString((Long.parseLong(people.getUidNumber())) + 1);
            logger.info("uidNumberFromLdap:" + uidNumber);
            return uidNumber;
        }
        return "0";
    }

    public static String getCrmRolesFromJobs(List<Jobs> jobs) {
        List<String> roles = new ArrayList<>();
        for (Jobs job : jobs) {
//          logger.info("JobOu="+job.getOu().toString());
            if (!job.getOu().toString().contains("CRM")) {
                continue;
            }
            roles.add(job.getOu().toString());
        }
        StringBuilder crmRoles = new StringBuilder();
        Pattern pattern = Pattern.compile("CRM_[A-Z_]+");
        Matcher matcher = pattern.matcher(roles.toString());
        while (matcher.find()) {
            if (crmRoles.length() > 0) {
                crmRoles.append(", ");
            }
            crmRoles.append(matcher.group());
        }
        return crmRoles.toString();
    }

    public String getSambaGrpSID(String jobName) {
        JobService jobService = null;
        Job job = jobService.findByName(jobName);
        if (job == null || StringUtils.isBlank(job.getSambaSID()))
            return null;
        return job.getSambaSID();
    }

    public static String makeDomainFromEnv(boolean isEnvPrd,String w){
        if(!isEnvPrd){
            if (w.contains("@linkeo.com")) {
                w = w.replace("@linkeo.com", "@testlinkeo.com");
            } else {
                w = w.concat("@testlinkeo.com");
            }
        }
        return w;
    }

    public static boolean verifyMail(String... mail){
        for(String m : mail){
            if(StringUtils.isBlank(m) | !m.contains("@"))
                return false;
        }
        return true;
    }
}
