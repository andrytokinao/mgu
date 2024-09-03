package com.linkeo.si.gestusr.services;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.zimbra.entity.ClassOfService;
import com.linkeo.zimbra.entity.Domain;
import com.linkeo.zimbra.entity.ListDiffusion;
import com.linkeo.zimbra.entity.ZimbraAccount;
import com.linkeo.zimbra.exception.ZimbraErrorException;
import com.linkeo.zimbra.service.ZimbraAdminService;
import com.sun.mail.smtp.SMTPTransport;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.joda.time.Instant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.repository.Query;
import org.springframework.stereotype.Service;

import javax.mail.*;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.naming.AuthenticationException;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.*;

import static com.linkeo.si.gestusr.utils.Utils.*;
import static java.util.List.*;
import static org.apache.tapestry5.beaneditor.DataTypeConstants.PASSWORD;

@Service
public class ClientZimbraService {
    /*
     *  Etapes de création d'un compte utilisateur Zimbra sont:
     *  1. Configuration COS(Le CosId (ID de Classe de Service: IdCos => Random: chaine de caractère aléatoire, Nom, Description, Commentaire) dans Zimbra est important car il définit les paramètres de configuration et les fonctionnalités associées à un compte utilisateur.)
     *  2. Configuration du nom de domaine. Par défaut "linkeo.it"(Inutile lors de la déclaration)
     *  3. Création d'un compte de l'utilisateur
     *  */

    private static final Log log = LogFactory.getLog(ClientZimbraService.class);
    public static final String HOST_SMTP = Config.getEnv("zim.test.host.smtp", "zim.testlinkeo.com");
    public static final int PORT_HOST = Config.getEnvAsInteger("zim.test.host.port", 465);// 587

    @Autowired
    private UserGroupService userGroupService;
    @Autowired
    private JobService jobService;
    @Autowired
    private static DeclarationService declarationService;
    @Autowired
    private CommercialDao commercialDao;
    @Autowired
    private static PeopleDao peopleDao;
    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    private static ZimbraAdminService zimbraAdmin = null;


    public static synchronized ZimbraAdminService getZimbraAdminInstance() {
        try {
            if (zimbraAdmin == null) {
                zimbraAdmin = new ZimbraAdminService(TARGET_URL, TARGET_PORT, SERVER_LOGIN, SERVER_PASSWORD);
            }
        } catch (Exception e) {
            log.error("Error to connect zimbra server", e);
        }
        return zimbraAdmin;
    }

    public Declaration getDeclaration(Long idDeclaration) {
        return declarationService.findById(idDeclaration);
    }

    public UserGroup findUserGroup(String jobName) {
        UserGroup groupUser = null;
        // Test
        if (jobService == null) {
            groupUser = new UserGroup();
            groupUser.setIduserGroupe(6);
            groupUser.setActif(1);
            groupUser.setNom("Mada: Equipe technique");
            groupUser.setPays("MG");
            return groupUser;
        }
        Job jobLdap = jobService.findByName(jobName);
        if (jobLdap != null) {
            groupUser = userGroupService.findById(jobLdap.getIdUserGroupe());
        }
        return groupUser;
    }

    public ClassOfService cosUser(String jobName) {
        ClassOfService classOfService = null;
        String cosName = (CoreUtils.isEnvProd()) ? Utils.DEFAULT_COS : Utils.COS_DECLARATION; // Utiliser tout au log du test mais il faut changer par DEFAULT_COS lors de la mise en production.
        UserGroup groupUser = findUserGroup(jobName);
        if (groupUser != null) {
            String groupNameUser = groupUser.getNom();
            cosName = StringUtils.isNotEmpty(groupNameUser) ? groupNameUser.toLowerCase().replace(" ", "_").replace(":", "") : Utils.DEFAULT_COS;
        }
        for (ClassOfService c : findAllCos()) {
            // || COS_DECLARATION.equalsIgnoreCase(c.getName()) pour le test
            if (cosName.equalsIgnoreCase(c.getName()) || Utils.COS_DECLARATION.equalsIgnoreCase(c.getName())) {
                classOfService = c;
                break;
            }
        }
        return classOfService;
    }

    public ClassOfService findIdClassServiceZimbra(String cos) {
        ClassOfService classOfService = null;
        try {
            for (ClassOfService c : getZimbraAdminInstance().getAllCos()) {
                if (c.getName().equals(cos)) {
                    classOfService = c;
                    break;
                }
            }
        } catch (Exception exception) {
            log.error("Process to find cos is failed: {}", exception);
        }
        return classOfService;
    }

    public String findEmailRedirectAccount(String uidResponsableOrRemplacant, String uidUser) {
        CrmUtilisateur commercialCrm;
        Commercial commercial;
        if (StringUtils.isNotEmpty(uidResponsableOrRemplacant)) {
            People userResp = Utils.ldapGetPeopleByUid(peopleDao, uidResponsableOrRemplacant);
            if (userResp != null) {
                return userResp.getEmail();
            }
        } else {
            commercial = commercialDao.findByUidCommercial(uidUser);
            if (commercial != null) {
                if (commercial.getZone() > 0) {
                    commercial = commercialDao.findOfficeManagerForZone(commercial.getZone());
                    if (commercial != null && StringUtils.isNotEmpty(commercial.getUidCommercial())) {
                        commercialCrm = crmUtilisateurDao.findByUidUtilisateur(commercial.getUidCommercial());
                        if (commercialCrm != null && StringUtils.isNotEmpty(commercialCrm.getEmail())) {
                            return commercialCrm.getEmail();
                        }
                    }
                } else {
                    commercial = commercialDao.findOfficeManagerForZone(commercial.getBureau());
                    if (commercial != null && StringUtils.isNotEmpty(commercial.getUidCommercial())) {
                        commercialCrm = crmUtilisateurDao.findByUidUtilisateur(commercial.getUidCommercial());
                        if (commercialCrm != null && StringUtils.isNotEmpty(commercialCrm.getEmail())) {
                            return commercialCrm.getEmail();
                        }
                    }
                }
            }
        }
        return DEFAULT_EMAIL_REDIRECT;
    }

    public HashMap zimbraInscription(DeclarationDataBean declarationDataBean) {
        String emailUser = declarationDataBean.getLinkeoMail();
        String passwordUser = declarationDataBean.getPassword();
        String uidUserDeclared = declarationDataBean.getUid();
        String fullName = (declarationDataBean.getFirstName()).concat(declarationDataBean.getLastName());
        HashMap inscriptionZimbra = new HashMap();
        try {
            String cosIdDeclaration = cosUser(declarationDataBean.getJob()).getId();

            String uidUser = StringUtils.isNotEmpty(uidUserDeclared) ? uidUserDeclared : emailUser.substring(0, emailUser.indexOf("@"));
            ZimbraAccount account = new ZimbraAccount(
                    declarationDataBean.getFirstName(),
                    fullName, declarationDataBean.getLastName(),
                    uidUser,
                    emailUser,
                    cosIdDeclaration,
                    ZimbraAccount.Status.active,
                    DEFAULT_QUOTA_ACCOUNT);

            account = getZimbraAdminInstance().createOrGetAccount(
                    account,
                    emailUser,
                    (passwordUser.length() >= 10) ? passwordUser : generateRandomPassword(10));

            //  TODO : à tester
            ListDiffusion listDiffusion = new ListDiffusion(
                    "78979047",
                    "linkeo.diffusion@testlinkeo.com",// ceci doit toujours être une nouvelle adresse mail
                    "Linkeo Mada",
                    "Liste de diffusion Linkeo Mada");
            List<String> members = listDiffusion.getMembers();
            members.add(declarationDataBean.getLinkeoMail());
            listDiffusion.setMembers(members);
            getZimbraAdminInstance().modifyListDiffusion(listDiffusion);

            Pair<String, String> idUsers = Pair.of(emailUser, account.getId());
            Pair<String, String> passwords = Pair.of(emailUser, account.getPassword());

            inscriptionZimbra.put("idUsers", idUsers);
            inscriptionZimbra.put("passwords", passwords);
            log.debug(
                    "Process to create account zimbra is success[idAccount: " + account.getId()
                        + " Email: " + account.getEmail()
                        + "  Password: " + account.getPassword() + " Quota: " + account.getQuota() + "]");
            return inscriptionZimbra;
        } catch (Exception e) {
            log.error("Process to create account zimbra is failed: {}", e);
            inscriptionZimbra.put("error", e.getMessage());
        }
        return inscriptionZimbra;
    }

    public boolean updateAccountZimbraOfDeparture(String uidZimbraUser, Hashtable<String, String> infoUser) {
        try {
            ZimbraAccount account = findAccountZimbraByUidUser(uidZimbraUser);
            if (StringUtils.isNotEmpty(infoUser.get("password_account"))) {
                getZimbraAdminInstance().setPasswordAccount(account, infoUser.get("password_account"));
            }
            if (StringUtils.isNotEmpty(infoUser.get("quota_bytes_storage_account"))) {
                account.setQuota(infoUser.get("quota_bytes_storage_account"));
            }
            if (StringUtils.isNotEmpty(infoUser.get("mail_redirect_account"))) {
                /*
                 * Le bug ici était le fait qu'on n'a pas instancié redirections
                 * Du coup on ne pouvait pas faire setRedirections(..)
                 */
                List<String> redirections = new ArrayList<>();
                redirections.add(infoUser.get("mail_redirect_account"));
                account.setRedirections(redirections);
            }
            ClassOfService cosDeparture = findIdClassServiceZimbra(COS_DECLARATION_DEPARTURE);
            if (cosDeparture != null) {
                account.setCosId(cosDeparture.getId());
                getZimbraAdminInstance().modifyAccount(account);
                return true;
            }
        } catch (Exception e) {
            log.error("Process to update account zimbra of departure is failed: {}", e);
            return false;
        }
        return false;
    }

    public boolean updateAccountZimbra(PeopleDao pdao, ClassOfService newCos, DeclarationDataBean declarationDataBean, String linkeoMail) {
        try {
            String uidUser = declarationDataBean.getUid();
            String uidZimbraUser = getNameFromMail(linkeoMail);

            // J'ai utilisé le PeopleDao qui a déjà été déclaré dans ZimbraUserAssociation, le peopleDao de
            People user = pdao.findByUid(uidUser);
            String fullName = (user.getFirstName()).concat(user.getLastName());
            ZimbraAccount accountUpdated = findAccountZimbraByUidUser(uidZimbraUser);

            if (accountUpdated != null && user != null) {
                ZimbraAccount account = new ZimbraAccount(declarationDataBean.getFirstName(), fullName, declarationDataBean.getLastName(), uidUser, linkeoMail, newCos.getId(), ZimbraAccount.Status.active, accountUpdated.getQuota());
                account = getZimbraAdminInstance().createOrGetAccount(account, user.getEmail(), StringUtils.isNotEmpty(user.getUserpassword()) ? user.getUserpassword() : generateRandomPassword(10));
                getZimbraAdminInstance().modifyAccount(account);
                return true;
            }
            return false;
        } catch (Exception exception) {
            log.error("Update account if change information user: {}", exception);
            return false;
        }
    }

    public List<ClassOfService> findAllCos() {
        try {
            return getZimbraAdminInstance().getAllCos();
        } catch (Exception exception) {
            log.error("Error to find Class Of Service zimbra: {}", exception);
        }
        return Arrays.asList(null);
    }

    public ZimbraAccount findAccountZimbraByIdUser(String idUserZimbra) {
        try {
            // 5a9b5360-549c-4b9e-a1e3-67e6d4856c6e
            ZimbraAccount account = getZimbraAdminInstance().getAccount(ZimbraAccount.By.id, idUserZimbra);
            return account;
        } catch (Exception e) {
            log.error("Process to find account user by #id: " + idUserZimbra + " is failed");
        }
        return null;
    }

    public static ZimbraAccount findAccountZimbraByUidUser(String uidUser) {
        ZimbraAccount account = null;
        try {
            account = getZimbraAdminInstance().getAccount(ZimbraAccount.By.name, uidUser);
        } catch (Exception e) {
            log.error("Process to find account user by #id: " + uidUser + " is failed");
        }
        return account;
    }

    public ClassOfService findCosAccountZimbra(ZimbraAccount zimbraAccount) {
        ClassOfService cosTarget = null;
        try {
            for (ClassOfService cos : getZimbraAdminInstance().getAllCos()) {
                if (StringUtils.equalsIgnoreCase(cos.getId(), zimbraAccount.getCosId())) {
                    cosTarget = cos;
                    break;
                }
            }
        } catch (Exception e) {
            log.error("Error to find cos user: {}", e);
        }
        return cosTarget;
    }

    public String updatePasswordAccountZimbra(String uidUser, String passwordUser) {
        try {
            ZimbraAccount accountUser = findAccountZimbraByUidUser(uidUser);
            if (StringUtils.isNotEmpty(passwordUser)) {
                getZimbraAdminInstance().setPasswordAccount(accountUser, passwordUser);
            }
            getZimbraAdminInstance().modifyAccount(accountUser);
        } catch (Exception exception) {
            log.error("Process to updated password account is failed: {}", exception);
        }
        return passwordUser;
    }

    // Utiliser en cas de départ
    public boolean deleteAccountZimbra(String idUser) {
        try {
            getZimbraAdminInstance().deleteAccount(idUser);
            return true;
        } catch (Exception e) {
            log.error("Process to delete account zimbra is failed: {}", e);
            return false;
        }
    }

    public Properties getPropertiesProtocol() {
        Properties props = new Properties();
        props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");// Contactez l'administrateur système du serveur SMTP: configuration SSL/TLS du serveur SMTP
        props.put("mail.smtp.auth", "true");
        // props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", HOST_SMTP);
        props.put("mail.smtp.port", PORT_HOST);
        return props;
    }

    public Session sessionSendMailZimbra(final String login, final String passwordAccount) {
        return Session.getInstance(getPropertiesProtocol(),
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(login, passwordAccount);
                    }
                });
    }

    public boolean sendMailZimbra(final String login, final String passwordAccount, String addressEmailRecepteur, String emailContent, String emailSubject) {
        String emetteur = login;
        String recepteur = addressEmailRecepteur;
        String coordonnesMail = "Message de la part de M. " + emetteur + "à Toi M. " + recepteur;
        String url = "smtp://admin@zim.testlinkeo.com";
        try {

            Session session = sessionSendMailZimbra(login, passwordAccount);
            session.setPasswordAuthentication(new URLName(url), new PasswordAuthentication(
                    "admin@testlinkeo.com", "D4CnaT49m"
            ));
            SMTPTransport smtpTransport = (SMTPTransport) session.getTransport("smtps");
            smtpTransport.connect(HOST_SMTP, PORT_HOST, login, passwordAccount);
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emetteur));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(addressEmailRecepteur));
            message.setSubject(emailSubject);
            message.setText(emailContent);

            smtpTransport.sendMessage(message, message.getAllRecipients());
            log.debug("Message bien envoyé: [" + coordonnesMail + "]");
            return true;
        } catch (MessagingException e) {
            log.error("Process to send mail is failed: {}", e);
        }
        return false;
    }

    public static String generateRandomPassword(int len) {
        // Gamme ASCII – alphanumérique (0-9, a-z, A-Z)
        final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            int randomIndex = random.nextInt(chars.length());
            sb.append(chars.charAt(randomIndex));
        }

        return sb.toString();
    }

    // Reste à faire: modifyListDiffusion(ListDiffusion ldd): Créer une liste de diffusion par mail ou d’un groupe de contacts

    public static void main(String[] args) {
//        ClientZimbraService clientZimbra = new ClientZimbraService();
        System.out.println("start");
        // http://wpad.linkeo.mg

        // User 1: hdivanne@testlinkeo.com => ea74xhAxg7899
        // User 2: mgracia@testlinkeo.com => ea74xhAxg1992

//        DeclarationDataBean newUser = new DeclarationDataBean();
//        newUser.setFirstName("Manantsoa");
//        newUser.setLastName("Fanorenana Fitia");
//        newUser.setUid("mffitia");
//        newUser.setPassword("ea74xh");// ea74xhAxg1990
//        newUser.setPersonalMail("mffitia@testlinkeo.com");
//        newUser.setJob("Mada: Equipe technique");
//
//         HashMap userCreate = clientZimbra.zimbraInscription(newUser);

//         ZimbraAccount  accountUser1 =  clientZimbra.findAccountZimbraByIdUser("5a9b5360-549c-4b9e-a1e3-67e6d4856c6e");
//         System.out.println(accountUser1.toString());
//        String u_zimbra = clientZimbra.toString();
//        System.out.println("u_zimbra: "+u_zimbra);
//        String newPassword = clientZimbra.updatePasswordAccountZimbra("tmiara", "ea74xhAAAAAAAA");
//        System.out.println("newPassword: "+newPassword);
        // ZimbraAccount accountUser2 = clientZimbra.findAccountZimbraByUidUser("mffitia");
        // ClassOfService cosUser = clientZimbra.findCosAccountZimbra(accountUser2);

//        Hashtable<String, String> infoUsers = new Hashtable<>();
//        String email = "user.linkeo286@linkeo.com";
//        infoUsers.put("password_account", "cjdurythgn");
//        infoUsers.put("quota_bytes_storage_account", "0");
//        infoUsers.put("mail_redirect_account", email);
//        String uidZimbraUser = getNameFromMail(email);
//        boolean isProcessSuccess = clientZimbra.updateAccountZimbraOfDeparture(uidZimbraUser, infoUsers);
//        System.out.println("isProcessSuccess: "+isProcessSuccess);


//        People p = new People();
//
//        p.setDescription("test creation of  User");
//        p.setUid("dupon24");
//        p.setEmployeetype("Si");
//        p.setOu("si");
//        p.setFirstName("dupon2024");
//        p.setLastName("dupon2024");
//        p.setEmail("dupon24@linkeo.com");
//        p.setEmployerNumber("1234");
//        p.setDisplayName("dupon dupon");
//
////        sambaSID -> SID server + UID user SID for domain SMB-QG is
//        p.setSambaSID("S-1-5-21-3827710982-351117071-1632620213");
//        p.setSambaAcctFlags("U"); // U User / D Disabled
//        p.setSambaDomainName("SMB-QG");
//        p.setSambaNTPassword("324C707471D3967E11A3A04749244356"); // hash à baser sur le userPassword ldap
//        p.setSambaPrimaryGroupSID("qg_rd");
//        p.setSambaPwdLastSet("1542190373"); // timestamp linux


        //TODO : Test search mdp
        JSONObject jsonObject = new JSONObject();
        String jsonString = "{\"password\":\"j\u0004S[X\u0004f\u0002\"}";
        JSONObject jsonObj = JSONObject.fromObject(jsonString);
        String decryptedPwd = jsonObj.getString("password");
        decryptedPwd = Utils.decrypt(decryptedPwd.trim());
        System.out.println(decryptedPwd);

//        ListDiffusion listDiffusion = new ListDiffusion(
//                "78979047",
//                "linkeo.diffusion@testlinkeo.com",// ceci doit toujours être une nouvelle adresse mail
//                "Linkeo Mada",
//                "Liste de diffusion Linkeo Mada");
//        try {
//            getZimbraAdminInstance().createListDiffusion(listDiffusion);
//        } catch (AuthenticationException e) {
//            throw new RuntimeException(e);
//        } catch (ZimbraErrorException e) {
//            throw new RuntimeException(e);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

    }

}
