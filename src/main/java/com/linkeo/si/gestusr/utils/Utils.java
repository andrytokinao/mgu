package com.linkeo.si.gestusr.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.utils.date.DateUtils;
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
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * Created by wfarhat on 04/06/2015.
 */
public class Utils {
    /**
     * The logger.
     */
    protected static final Logger logger = Logger.getLogger(Utils.class);

    public static String generatePassword(String rawFirstName, String rawLastName, Date arrivalDate) {
        String firstName = StringUtils.defaultIfEmpty(cleanUp(rawFirstName), "john");
        String lastName = StringUtils.defaultIfEmpty(cleanUp(rawLastName), "doe");

        StringBuilder builder = new StringBuilder();

        builder.append(StringUtils.left(firstName, 3));
        builder.append(StringUtils.left(lastName, 3));

        builder.append('@');

        //arrivalDate de la forme yyyy-MM-dd'T'HH:mm:ssz, on veut recuperer le jour et le mois
        builder.append(String.format("%02d", DateUtils.extractDay(arrivalDate)));
        builder.append(String.format("%02d", DateUtils.extractMonth(arrivalDate)));

        return builder.toString();
    }

    public static String generateUid(CommercialDao commercialDao, String rawFirstName, String rawLastName) throws IllegalArgumentException {
        String firstName = cleanUp(rawFirstName);
        String lastName = cleanUp(rawLastName);

        if (StringUtils.isBlank(firstName) && StringUtils.isBlank(lastName)) {
            throw new IllegalArgumentException("First and last names cannot be empty (make sure that they contains at least one allowed character)");
        }

        String uid = String.format("%s%s", (!firstName.isEmpty() ? firstName.charAt(0) : ""), lastName);

        // let's try with more letters of firstname
        boolean found = commercialDao.existsByProperty("uidCommercial", uid);
        int index = 2;
        while (found && index <= firstName.length()) {
            uid = String.format("%s%s", firstName.substring(0, index), lastName);
            index++;
            found = commercialDao.existsByProperty("uidCommercial", uid);
        }

        // let's try with initial uid and a counter
        int cmp = 2;
        while (found && cmp < 100) {
            uid = String.format("%s%s%d", (!firstName.isEmpty() ? firstName.charAt(0) : ""), lastName, cmp);
            cmp++;
            found = commercialDao.existsByProperty("uidCommercial", uid);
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


    public static String comingDescriptionTicket(Declaration declaration) {

        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);


        StringBuilder descrption = new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");

        if (declarationDataBean.getDateBeginLinkeo() != null) {
            descrption.append("Date d'arrivée : *").append(formater.format(declarationDataBean.getDateBeginLinkeo())).append("*");
        }

        if (declarationDataBean.getHardware() != null) {
            descrption.append("\\\\ \\\\ " + "\n" + "|| Hardware à Fournir  ||____Fourni____||\n" + "| ").append(declarationDataBean.getHardware()).append(" |  (x)  |\n").append("| Telephone portable (IMEI: ___ S/N: ___) |  (x)  |\n").append("\n").append("\\\\\n").append("\\\\");
        }


        descrption.append("*Accès* \\\\ \\\\");

        if (declarationDataBean.getPersonalMail() != null) {
            descrption.append("|| Optimail-LNK  ||_____Fait_____||\n" + "| Boite perso ").append(declarationDataBean.getPersonalMail()).append(" |   (/)  |\n").append("| Liste service-site |   (/)  |\n").append("\n").append("\\\\");
        }


        if (StringUtils.isNotBlank(declaration.getUidUser())) {
            descrption.append("\n" + "\\\\\n" + "\n" + "|| LDAP (copier les droits de ___)  ||_____Fait_____||\n" + "|  uid ").append(declaration.getUidUser()).append("  |   (/)  |\n").append("|  Associer le bon job  |   (/)  |\n").append("\n").append("\\\\\n");
        }


        if (declarationDataBean.getTelLinkeo() != null) {
            descrption.append("\\\\\n" + "\n" + "||  ORANGE  ||_____Fait_____||\n" + "|  Attribution abonnement voix (Numéro:").append(declarationDataBean.getTelLinkeo()).append(")  |  (/)  |\n").append("| Test entrant |  (/)  |\n").append("| Test sortant  |  (/)  |\n").append("\n").append("\\\\");
        }

        if (StringUtils.isBlank(declaration.getJiraTicket())) {
            descrption.append("||   JIRA ||_____Fait_____||\n" + "| Compte créé ").append(declarationDataBean.getTelLinkeo()).append(" |  (/)  |\n").append("| Mettre dans groupe \n").append("* Linkeo\n").append("* jira-users\n").append("* Groupe Linkeo |  (/)  |\n").append("\\\\");
        }


        /*if (StringUtils.isNotBlank(declaration.getUidUser())) {
            descrption.append("LDAP (copier les droits de ) ||____Fait____|| \\\\ | uid (*" + declaration.getUidUser() + "* | {color:green}(X){color} | \\\\");
        }
*/


        /*
         * todo add other element of description
         */
        return descrption.toString();
    }


    public static String departDescriptionTicket(Declaration declaration, DeclarationDataBean declarationDataBean) {

        StringBuilder descrption = new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");

        if (declarationDataBean.getDateBeginLinkeo() != null) {
            descrption.append("Date départ : *").append(formater.format(declarationDataBean.getDateLeavingLinkeo())).append("*\\\\");
        }

        /*
         * to do add other part of description
         */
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

    public static String generateMessageArriveeBodyToRH(String firstName, String lastName, String poste) {

        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons que ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" vient d'être enregistré(e) au poste de ");
        builder.append(poste);
        builder.append(".\n\nCordialement,\n\n");
        builder.append("L'équipe support");

        return builder.toString();
    }

    public static String generateMessageDepartBodyToRH(String firstName, String lastName, Date dateDepart) {

        StringBuilder builder = new StringBuilder();
        builder.append("Nous vous informons du départ prochain de Linkeo de ");
        builder.append(firstName);
        builder.append(" ");
        builder.append(lastName);
        builder.append(" à partir du ");
        builder.append(DateFormat.getDateInstance().format(dateDepart));
        builder.append(".\n\nCordialement,\n\n");
        builder.append("L'équipe support");

        return builder.toString();
    }

    public static String generateMessageBodyToManager(String firstName, String lastName, String uid, String password) {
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

    public static String generateMessageDepart() {
        /*
         * to do chager la signature et l'implémentation du méthode
         */
        return "depart utilisateur";
    }

    public static String createTicketArrivee(Declaration declaration, Zone zone, Organisation organisation) {
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
        String summary = "";
        if (zone != null && organisation != null) {
            summary = "Arrivée : Commercial " + organisation.getNomOrganisation() + " - " + zone.getNomZone() + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
        }
        String description = comingDescriptionTicket(declaration);
        return createTicket(declaration, summary, description);
    }

    public static String createTicketDepart(Declaration declaration, Zone zone, Organisation organisation) {
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
        String summary = "";
        if (zone != null && organisation != null) {
            summary = "Départ : Commercial " + organisation.getNomOrganisation() + " - " + zone.getNomZone() + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
        }
        String description = departDescriptionTicket(declaration, declarationDataBean);
        return createTicket(declaration, summary, description);
    }

    public static String createTicket(Declaration declaration, String summary, String description) {
        String ticketKey = null;
        try {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            JiraService jiraService = new JiraService();
            JSONObject resultExecuteService = jiraService.createTicket(description, summary, declaration.getUidCreateur());
            String res = resultExecuteService.get("result").toString();
            ticketKey = resultExecuteService.get("message").toString();
            if (!CoreUtils.isEnvProd() && StringUtils.equalsIgnoreCase(res, "false")) {
                //Si on est en dev, il est possible que le jira it n'ait pas l'utilisateur associé,
                // on utilise alors un UID de l'équipe IT
                resultExecuteService = jiraService.createTicket(description, summary, GestusrConstants.UID_DEV);
                res = resultExecuteService.get("result").toString();
                ticketKey = resultExecuteService.get("message").toString();
            }
            if (StringUtils.equalsIgnoreCase(res, "true")) {
                logger.info("Ticket created with key " + ticketKey);
                declaration.setJiraTicket(ticketKey);
            } else {
                logger.error("Error while creating Ticket " + ticketKey);
            }
            logger.info("le resultat d'execution de webservice est " + res);

        } catch (Exception e) {
            logger.error("Error while calling the webservice of ticket creation", e);
        }
        return ticketKey;
    }

    public static void updateDescriptionOfTicket(Declaration declaration) {
        try {
            String description = comingDescriptionTicket(declaration);
            JiraService jiraService = new JiraService();
            JSONObject resultExecuteService = jiraService.updateTicket(declaration.getJiraTicket(), description);
            String res = resultExecuteService.get("result").toString();
            String ticketKey = resultExecuteService.get("message").toString();
            if (StringUtils.equalsIgnoreCase(res, "true")) {
                logger.info("Ticket updated with key " + ticketKey);
                declaration.setJiraTicket(ticketKey);
            } else {
                logger.error("Errror while updated Ticket " + ticketKey);
            }
            logger.info("le resultat d'execution de webservice est " + res);

        } catch (Exception e) {
            logger.error("Errror while calling the webservice of ticket update", e);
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


    /**
     * Helper classes cannot be instanciated.
     */
    private Utils() {
    }
}
