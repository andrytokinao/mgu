package com.linkeo.si.gestusr.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.*;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Pays;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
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
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.naming.Name;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttribute;
import javax.naming.directory.DirContext;
import javax.naming.directory.ModificationItem;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Created by wfarhat on 04/06/2015.
 */
public class Utils {
    /**
     * The logger.
     */
    protected static final Logger logger = Logger.getLogger(Utils.class);

    /**
     * Helper classes cannot be instanciated.
     */
    private Utils() {
    }

    public static String generatePassword() {

        char[] pswd = RandomPasswordGenerator.generatePswd(12, 12, 2, 3, 0);
        return new String(pswd);
    }

    public static String encrypt(String password) {
        String crypte = "";
        for (int i = 0; i < password.length(); i++) {
            int c = password.charAt(i) ^ 48;
            crypte = crypte + (char) c;
        }
        return crypte;
    }

    public static String decrypt(String password) {
        String aCrypter = "";
        for (int i = 0; i < password.length(); i++) {
            int c = password.charAt(i) ^ 48;
            aCrypter = aCrypter + (char) c;
        }
        return aCrypter;
    }

    public static String generateUid(PeopleDao peopleDao, String rawFirstName, String rawLastName) throws IllegalArgumentException {
        String firstName = cleanUp(rawFirstName);
        String lastName = cleanUp(rawLastName);

        if (StringUtils.isBlank(firstName) && StringUtils.isBlank(lastName)) {
            throw new IllegalArgumentException("First and last names cannot be empty (make sure that they contains at least one allowed character)");
        }

        String uid = String.format("%s%s", (!firstName.isEmpty() ? firstName.charAt(0) : ""), lastName);

        // let's try with more letters of firstname
        boolean found = existsInLDAP(peopleDao, uid);
        int index = 2;
        while (found && index <= firstName.length()) {
            uid = String.format("%s%s", firstName.substring(0, index), lastName);
            index++;
            found = existsInLDAP(peopleDao, uid);
        }

        // let's try with initial uid and a counter
        int cmp = 2;
        while (found && cmp < 100) {
            uid = String.format("%s%s%d", (!firstName.isEmpty() ? firstName.charAt(0) : ""), lastName, cmp);
            cmp++;
            found = existsInLDAP(peopleDao, uid);
        }

        return uid;
    }

    private static boolean existsInLDAP(PeopleDao peopleDao, String uid) {
        try {
            People people = peopleDao.findByUid(uid);
            return people != null;
        } catch (Exception e) {

        }
        return false;
    }

    public static String generateMailLinkeo(PeopleDao peopleDao, String rawFirstName, String rawLastName) throws IllegalArgumentException {

        String firstName = StringUtils.defaultIfEmpty(cleanUp(rawFirstName), "john");
        String lastName = StringUtils.defaultIfEmpty(cleanUp(rawLastName), "doe");
        StringBuilder mailBuilder = new StringBuilder();
        ;
        boolean isValid = false;
        int i = 0;
        while (!isValid) {
            mailBuilder.append(firstName);
            mailBuilder.append(".");
            mailBuilder.append(lastName);
            if (i > 0) {
                mailBuilder.append(i);
            }
            mailBuilder.append("@linkeo.com");
            List<People> peoples = peopleDao.findByAttribute(People.MAIL, mailBuilder.toString());
            if (peoples.isEmpty()) {
                isValid = true;
            } else {
                mailBuilder = new StringBuilder();
            }
            i++;
        }

        return mailBuilder.toString();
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

    public static String departDescriptionTicket(Declaration declaration, ActionService actionService, DeclarationDataBean declarationDataBean, PeopleDao peopleDao, ResourceBundle rb) {
        //TODO Code Specifique Commercial : à modifier pour prendre en compte les autres jobs
        StringBuilder descrption = new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");

        if (declarationDataBean.getDateLeavingLinkeo() != null) {
            descrption.append(rb.getString("leaving_date")).append(formater.format(declarationDataBean.getDateLeavingLinkeo())).append("*");
        }

        descrption.append(" \\\\ \\\\ " + "\n" + rb.getString("title.hardware_get_back"));
        descrption.append("| ").append(rb.getString("workstation")).append(" |  (x)  |\n");
        descrption.append("| ").append(rb.getString("cellular")).append(" |  (x)  |\n");
        descrption.append("\n").append(" \\\\ ");

        List<Action> actions = actionService.findAllActionsOfDeclaration(declaration);

        descrption.append(rb.getString("title.cancel_access"));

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
            try {
                People people = peopleDao.findByUid(declarationDataBean.getUidResponsableOrRemplacant());
                if (people != null && people.getEmail() != null && !people.getEmail().isEmpty()) {
                    forward = people.getEmail();
                }
            } catch (Exception e) {
                //responsable/remplacant pas trouvé
            }
        }

        //descrption.append("\n" + " \\\\ \n" + "\n" + "|| Optimail-LNK  ||_____Fait_____||\n" + "| Modifier le mot de passe ").append(" |   " + done + "  |\n").append("| Boite perso (forward vers email: " + forward + ") |   " + done + "  |\n").append("| Retirer de tous les groupes, mettre dans le groupe DEPART |   " + done + "  |\n");
        //TODO decommenter la ligne précédente et supprimer la ligne suite quand les services de suppression de groupes et de redirection dans Optimail seront en place
        descrption.append("\n" + " \\\\ \n" + "\n" + rb.getString("title.optimail") + rb.getString("modify_password")).append(" |   " + done + "  |\n").append(rb.getString("personal_mail") + forward + ") |   (x)  |\n").append(rb.getString("departure_group"));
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
        descrption.append(" \\\\ \n" + "\n" + rb.getString("title.ldap") + rb.getString("modify_password")).append("  |   " + done + "  |\n").append(rb.getString("404") + done + "  |\n");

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
        descrption.append(rb.getString("disassociation") + done + "  |\n").append("\n").append(" \\\\ ");

        descrption.append(" \\\\ \n" + "\n" + rb.getString("title.orange")).append(rb.getString("liberate_subscription")).append(rb.getString("lastname")).append(rb.getString("firstname"));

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
        descrption.append(" \\\\ \n" + "\n" + rb.getString("title.jira") + rb.getString("changing_password")).append(" |  (x)  |\n").append(rb.getString("withdraw_group") + done + "  |\n").append(" \\\\ ");

        descrption.append(rb.getString("final_commentary"));

        return descrption.toString();
    }

    public static boolean sendEmail(String from, String to, String subject, String msgBody) {

        Properties props = new Properties();
        props.setProperty("mail.smtp.host", "smtp.linkeo.com");
        Session session = Session.getDefaultInstance(props, null);
        MimeMessage msg;
        try {
            msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.addRecipient(Message.RecipientType.TO,
                    new InternetAddress(to));
            msg.setSubject(subject, "UTF-8");
            msg.setText(msgBody, "UTF-8");
            Transport.send(msg);
            logger.info("Send Mail: success to " + to + " : Success");
            return true;
        } catch (AddressException e) {
            logger.error("Error while sending email to " + to + ": " + e.getMessage());
            return false;
        } catch (MessagingException e) {
            logger.error("Error while sending email to " + to + ": " + e.getMessage());
            return false;
        }
    }

    public static String generateMessageArriveeBodyToRH(DeclarationDataBean declarationDataBean, ZoneDao zoneDao) {

        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons que ");
        builder.append(declarationDataBean.getFirstName());
        builder.append(" ");
        builder.append(declarationDataBean.getLastName());
        builder.append(" vient d'être enregistré(e) au poste de ");
        builder.append(declarationDataBean.getJob());
        builder.append(".\n\nVoici quelques informations complémentaires : \n\n");
        builder.append("Adresse : ");
        builder.append(declarationDataBean.getAddress());
        builder.append(" ");
        builder.append(declarationDataBean.getZip());
        builder.append(", ");
        builder.append(declarationDataBean.getCity());
        builder.append("\nTéléphone personnel : ");
        builder.append(declarationDataBean.getPersonalTel());
        builder.append("\nEmail personnel : ");
        builder.append(declarationDataBean.getPersonalMail());
        builder.append("\nEmail Linkeo : ");
        builder.append(declarationDataBean.getLinkeoMail());
        builder.append("\nZone : ");
        Zone zone = zoneDao.findById(Integer.valueOf(declarationDataBean.getZone()));
        builder.append(zone.getNomZone());
        if (StringUtils.isNotBlank(declarationDataBean.getDepartement())) {
            builder.append("\nDépartements : ");
            builder.append(declarationDataBean.getDepartement());
        }
        builder.append("\nArrivée prévue : ");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");
        builder.append(formater.format(declarationDataBean.getDateBeginLinkeo()));
        if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
            builder.append("\nDate d'arrivée formation Paris : ");
            builder.append(formater.format(declarationDataBean.getDateOfarrivalParisTraining()));
        }
        if (declarationDataBean.getSingleLaunch() != null) {
            builder.append("\nDate de lancement seul sur le terrain : ");
            builder.append(declarationDataBean.getSingleLaunch());
        }
        if (declarationDataBean.getWeekOfRdv() != null) {
            builder.append("\nDate de début prise des RDV par le CDA : ");
            builder.append(declarationDataBean.getWeekOfRdv());
        }
        builder.append("\n\nCordialement,\n\n");
        builder.append("L'équipe support");

        return builder.toString();
    }

    public static String generateMessageDepartBodyToSupport(String firstName, String lastName, Date dateDepart) {

        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons du départ prochain de Linkeo de ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" à compter du ");
        builder.append(DateFormat.getDateInstance().format(dateDepart));
        builder.append(".\nLes accès seront coupés au lendemain de la date de départ. ");
        builder.append("\n\nCordialement,\n\n");
        builder.append("L'équipe RH");

        return builder.toString();
    }

    public static String generateMessageArriveeBodyToManager(String firstName, String lastName, String uid, String password) {
        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons que ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" vient d'être enregistré(e) dans le LDAP, Jira et CRM avec les identifiants suivants :\n");
        builder.append("Login : ");
        builder.append(uid);
        builder.append("\nMot de passe : ");
        builder.append(password);
        builder.append("\n\nCordialement,\n\n");
        builder.append("L'équipe support");

        return builder.toString();
    }

    public static String generateMessageArriveeBodyToSupportForGroups(String firstName, String lastName, String email) {
        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons que le compte mail de ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" (");
        builder.append(email);
        builder.append(")");
        builder.append(" a bien été créé. Le compte doit maintenant être associé aux groupes dans Optimail.");
        builder.append("\n\nCordialement.");
        return builder.toString();
    }

    public static String generateMessageDepartBodyToSupportForGroups(String firstName, String lastName, String email) {
        StringBuilder builder = new StringBuilder();
        builder.append("Suite au départ de ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" (");
        builder.append(email);
        builder.append(")");
        builder.append(", le compte mail doit être retiré des groupes et être placé dans le groupe DEPART.");
        builder.append("\n\nCordialement.");
        return builder.toString();
    }

    public static String generateMessageUpdateUserBodyToSupport(String firstName, String lastName) {
        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons que les modifications demandées concernant ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" sont maintenant effectives dans LDAP, Jira et CRM.");
        builder.append("\n\nCordialement.");
        return builder.toString();
    }

    public static String generateMessageDeclarationsValidationBodyToSupport() {
        StringBuilder builder = new StringBuilder();
        builder.append("Des déclarations d'arrivée sont en attente de validation.\n");
        builder.append("Cliquer sur le lien suivant pour y accéder :\n\n");
        if (!CoreUtils.isEnvProd()) {
            builder.append(GestusrConstants.URl_APP_DEV);
        } else {
            builder.append(GestusrConstants.URl_APP_PROD);
        }
        builder.append("\n\nCordialement.");
        return builder.toString();
    }

    /**
     * Renvoi le resourceBundle associé à la Locale de la personne qui créé l'entrée dans mgu
     * @param declaration
     * @param crmUtilisateurDao
     * @return
     */
    private static ResourceBundle findCreatorLocaleBundle(Declaration declaration, CrmUtilisateurDao crmUtilisateurDao) {
        //TODO changer pknight par declaration.getuidcreateur()
        List<CrmUtilisateur> crmUtilisateur = crmUtilisateurDao.findByProperty("uid_utilisateur", declaration.getUidCreateur());
        ResourceBundle rb = null;
        if(!crmUtilisateur.isEmpty()) {
            Locale locale = new Locale(crmUtilisateur.get(0).getPays());
            rb = ResourceBundle.getBundle("com.linkeo.si.gestusr.utils.ticket", locale);
        }
        return rb;
    }

    public static String createTicketArrivee(JiraClientConnector jiraClientConnector, Declaration declaration, Zone zone, Organisation organisation, ActionService actionService,
                                             CrmUtilisateurDao crmUtilisateurDao) {


        ResourceBundle rb = findCreatorLocaleBundle(declaration, crmUtilisateurDao);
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
            summaryMasterTicket = "Commercial " + orga + " - " + nomZone + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
          //  summarySubTask = rb.getString("arrival") + summaryMasterTicket;
        } else {
            summaryMasterTicket = "Commercial " + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
          //  summarySubTask = rb.getString("arrival") + summaryMasterTicket;
        }
        String description = comingDescriptionTicket(declaration, actionService, declarationDataBean);
        return createTicket(jiraClientConnector, declaration, summaryMasterTicket, summarySubTask, description);
    }

    public static String createTicketDepart(JiraClientConnector jiraClientConnector, Declaration declaration, Zone zone, Organisation organisation, ActionService actionService,
                                            CrmUtilisateurDao crmUtilisateurDao) {
        ResourceBundle rb = findCreatorLocaleBundle(declaration, crmUtilisateurDao);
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
            summaryMasterTicket = "Commercial " + orga + " - " + nomZone + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            summarySubTask = rb.getString("departure") + summaryMasterTicket;
        } else {
            summaryMasterTicket = "Commercial " + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            summarySubTask = rb.getString("departure") + summaryMasterTicket;
        }
        String description = departDescriptionTicket(declaration, actionService, declarationDataBean, null, rb);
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

    public static void updateDescriptionOfTicket(Declaration declaration, ActionService actionService, PeopleDao peopleDao,
                                                 JiraClientConnector clientConnector, CrmUtilisateurDao crmUtilisateurDao) {
        try {
            ResourceBundle  rb = findCreatorLocaleBundle(declaration, crmUtilisateurDao);
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            String description;
            String pwd = null;
            if (declarationDataBean.getDateLeavingLinkeo() != null) {
                description = departDescriptionTicket(declaration, actionService, declarationDataBean, peopleDao, rb);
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

    public static void removeMember(LdapTemplate ldapTemplate, Jobs jobs, String buildFullDn) {
        assert jobs != null;
        Name dn = buildDn(jobs.getCn());

        if (jobs.getMembers().contains(buildFullDn.toString())) {
            ModificationItem member[] = new ModificationItem[1];
            member[0] = new ModificationItem(DirContext.REMOVE_ATTRIBUTE, new BasicAttribute("member", "" + buildFullDn));
            ldapTemplate.modifyAttributes(dn, member);
        }
    }

    private static Name buildDn(String cn) {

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
        IDF;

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
                case "autre":
                default:
                    return AUTRE;
            }
        }
    }
}
