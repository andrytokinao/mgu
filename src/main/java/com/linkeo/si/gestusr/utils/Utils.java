package com.linkeo.si.gestusr.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.JiraService;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.ldap.core.AttributesMapper;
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
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Properties;

/**
 * Created by wfarhat on 04/06/2015.
 */
public class Utils {
    /**
     * The logger.
     */
    protected final Logger logger = Logger.getLogger(getClass());

    public static String generatePassword(String firstName, String lastName, String arrivalDate) {

        StringBuilder builder = new StringBuilder();
        if (firstName.length() < 3) {
            builder.append(firstName);
        } else {
            builder.append(firstName.substring(0, 3));
        }
        if (lastName.length() < 3) {
            builder.append(lastName);
        } else {
            builder.append(lastName.substring(0, 3));
        }
        builder.append("@");
        //arrivalDate de la forme yyyy-MM-dd'T'HH:mm:ssz, on veut recuperer le jour et le mois
        String[] split = arrivalDate.split("-");
        String month = split[1];
        split = split[2].split("T");
        String day = split[0];
        builder.append(day);
        builder.append(month);

        return builder.toString();
    }

    public static String generateUid(PeopleDao peopleDao, String firstName, String lastName) {
        int index = 2;
        String uid = firstName.charAt(0) + lastName;
        try {
            People p = peopleDao.findByUid(uid);
            while (index < firstName.length()) {
                uid = firstName.substring(0, index) + "" + lastName;
                p = peopleDao.findByUid(uid);
                index++;
            }
            int cmp = 1;
            while (cmp < 100) {
                uid = firstName + lastName + cmp;
                p = peopleDao.findByUid(uid);
                cmp++;
            }
        } catch (NameNotFoundException e) {
            return uid;
        }
        return uid;
    }


    public static String comingDescriptionTicket(Declaration declaration) {

        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);


        StringBuilder descrption = new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");

        if (declarationDataBean.getDateBeginLinkeo() != null) {
            descrption.append("Date d'arrivée : *" + formater.format(declarationDataBean.getDateBeginLinkeo()) + "*");
        }

        if (declarationDataBean.getHardware() != null) {
            descrption.append("\\\\ \\\\ " +
                    "\n" +
                    "|| Hardware à Fournir  ||____Fourni____||\n" +
                    "| " + declarationDataBean.getHardware() + " |  (x)  |\n" +
                    "| Telephone portable (IMEI: ___ S/N: ___) |  (x)  |\n" +
                    "\n" +
                    "\\\\\n" +
                    "\\\\");
        }


        descrption.append("*Accès* \\\\ \\\\");

        if (declarationDataBean.getPersonalMail() != null) {
            descrption.append("|| Optimail-LNK  ||_____Fait_____||\n" +
                    "| Boite perso " + declarationDataBean.getPersonalMail() + " |   (/)  |\n" +
                    "| Liste service-site |   (/)  |\n" +
                    "\n" +
                    "\\\\");
        }


        if (StringUtils.isNotBlank(declaration.getUidUser())) {
            descrption.append("\n" +
                    "\\\\\n" +
                    "\n" +
                    "|| LDAP (copier les droits de ___)  ||_____Fait_____||\n" +
                    "|  uid " + declaration.getUidUser() + "  |   (/)  |\n" +
                    "|  Associer le bon job  |   (/)  |\n" +
                    "\n" +
                    "\\\\\n");
        }


        if (declarationDataBean.getTelLinkeo() != null) {
            descrption.append("\\\\\n" +
                    "\n" +
                    "||  ORANGE  ||_____Fait_____||\n" +
                    "|  Attribution abonnement voix (Numéro:" + declarationDataBean.getTelLinkeo() + ")  |  (/)  |\n" +
                    "| Test entrant |  (/)  |\n" +
                    "| Test sortant  |  (/)  |\n" +
                    "\n" +
                    "\\\\");
        }

        if (StringUtils.isBlank(declaration.getJiraTicket())) {
            descrption.append("||   JIRA ||_____Fait_____||\n" +
                    "| Compte créé " + declarationDataBean.getTelLinkeo() + " |  (/)  |\n" +
                    "| Mettre dans groupe \n" +
                    "* Linkeo\n" +
                    "* jira-users\n" +
                    "* Groupe Linkeo |  (/)  |\n" +
                    "\\\\");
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
            descrption.append("Date départ : *" + formater.format(declarationDataBean.getDateDepart()) + "*\\\\");
        }

        /*
         * to do add other part of description
         */
        return descrption.toString();
    }


    public boolean sendEmail(String from, String to, String subject, String msgBody) {

        Properties props = new Properties();
        props.setProperty("mail.smtp.host", "smtp.linkeo.com");
        Session session = Session.getDefaultInstance(props, null);
        Message msg;
        try {
            msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.addRecipient(Message.RecipientType.TO,
                    new InternetAddress(to));
            msg.setSubject(subject);
            msg.setText(msgBody);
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

    public String generateMessageBodyToRH(String firstName, String lastName, String poste) {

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

    public String generateMessageBodyToManager(String firstName, String lastName, String uid, String password) {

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


    public String generateMessageDepart() {
        /*
         * to do chager la signature et l'implémentation du méthode
         */
        return "depart utilisateur";
    }

    public String createTicket(Declaration declaration, Zone zone, Organisation organisation) {

        String ticketKey = null;
        try {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            String summary = "";
            String description = "";
            if (zone != null && organisation != null) {
                summary = "Arrivée : commercial " + organisation.getNomOrganisation() + " - " + zone.getNomZone() + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
            }
            description = comingDescriptionTicket(declaration);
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
                logger.error("Errror while creating Ticket " + ticketKey);
            }
            logger.info("le resultat d'execution de webservice est " + res);

        } catch (Exception e) {
            logger.error("Errror while calling the webservice of ticket creation", e);
        }
        return ticketKey;
    }

    public void updateDescriptionOfTicket(Declaration declaration) {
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

    public List<Jobs> getJobsForUser(LdapTemplate ldapTemplate, String member) {
        AndFilter filter = new AndFilter();
        filter.and(new EqualsFilter("objectclass", "groupOfNames"));
        filter.and(new LikeFilter("member", member));
        return ldapTemplate.search("", filter.encode(), new JobsAttributMapper());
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
}
