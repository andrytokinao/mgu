package com.linkeo.si.gestusr.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.jira.ws.services.beans.TicketUserCreationDataBean;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.ldap.NameNotFoundException;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Properties;

/**
 * Created by wfarhat on 04/06/2015.
 */
public class Utils {
    /**
     * The logger.
     */
    protected final Logger logger = Logger.getLogger(getClass());

    /*
     * todo
     * change the implémentation of this method to be more intelligent and get more informations about
     * the strategy to be applicated
     */
    public static String generatePassword() {
        return ("12345");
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
                p = peopleDao. findByUid(uid);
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
                    "| "+declarationDataBean.getHardware()+" |  (x)  |\n" +
                    "| Telephone portable (IMEI: ___ S/N: ___) |  (x)  |\n" +
                    "\n" +
                    "\\\\\n" +
                    "\\\\");
        }



        descrption.append("*Accès* \\\\ \\\\");

        if (declarationDataBean.getPersonalMail() != null) {
            descrption.append("|| Optimail-LNK  ||_____Fait_____||\n" +
                    "| Boite perso "+declarationDataBean.getPersonalMail()+" |   (/)  |\n" +
                    "| Liste service-site |   (/)  |\n" +
                    "\n" +
                    "\\\\");
        }


        if(StringUtils.isNotBlank(declaration.getUidUser())){
            descrption.append("\n" +
                    "\\\\\n" +
                    "\n" +
                    "|| LDAP (copier les droits de ___)  ||_____Fait_____||\n" +
                    "|  uid "+declaration.getUidUser()+"  |   (/)  |\n" +
                    "|  Associer le bon job  |   (/)  |\n" +
                    "\n" +
                    "\\\\\n");
        }


        if (declarationDataBean.getTelLinkeo() != null) {
            descrption.append("\\\\\n" +
                    "\n" +
                    "||  ORANGE  ||_____Fait_____||\n" +
                    "|  Attribution abonnement voix (Numéro:"+declarationDataBean.getTelLinkeo()+")  |  (/)  |\n" +
                    "| Test entrant |  (/)  |\n" +
                    "| Test sortant  |  (/)  |\n" +
                    "\n" +
                    "\\\\");
        }

        if(StringUtils.isBlank(declaration.getJiraTicket())){
            descrption.append("||   JIRA ||_____Fait_____||\n" +
                    "| Compte créé "+declarationDataBean.getTelLinkeo()+" |  (/)  |\n" +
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

    public void updateDescriptionOfTicket(Declaration declaration) {
        TicketUserCreationDataBean ticketdata;

            /*
             * convert String to object
             */
        DeclarationDataBean declarationDataBean;

        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);

        String description = comingDescriptionTicket(declaration);

        String u;
        JSONObject reslutExecuteService;
        String ticketKey;
        String res;
        try {
            ticketdata = new TicketUserCreationDataBean(declaration.getJiraTicket(), description, null, null);
            JSONObject data = JSONObject.fromObject(ticketdata);

            u = GestusrConstants.PREFIX_URL_CREATE_TICKET + "" + URLEncoder.encode(data.toString(), "UTF-8");
            logger.debug(u);
            URL url = new URL(u);
            URLConnection connection = (URLConnection) url.openConnection();
            InputStream i = connection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(i));
            StringBuffer s = new StringBuffer();
            String line;
            boolean testFind = false;
            while ((line = br.readLine()) != null) {
                reslutExecuteService = JSONObject.fromObject(line);
                res = reslutExecuteService.get("result").toString();
                ticketKey = reslutExecuteService.get("message").toString();
                if (StringUtils.equalsIgnoreCase(res, "true")) {
                    logger.info("Ticket updated  key " + ticketKey);
                    declaration.setJiraTicket(ticketKey);
                } else {
                    logger.error("Errror while updating  Ticket");
                    logger.error(ticketKey);
                }
                logger.debug("le resultat d'execusion de webservice est " + res);
            }

        } catch (Exception e) {
            logger.error("Errror while calling the webservice of ticket update");
            logger.error(e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean sendEmail(String from, String to, String subject, String msgBody) {

        Properties props = new Properties();
        props.setProperty("mail.smtp.host", "localhost");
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
            logger.error("Errror while sending email to " + to);
            logger.error(e.getMessage());
            return false;
        } catch (MessagingException e) {
            logger.error("Errror while sending email to " + to);
            logger.error(e.getMessage());
            return false;
        }

    }

    public String generateMassageBodyToRH() {
        /*
         * to do chager la signature et l'implémentation du méthode
         */
        return "un nouvel utilisateur qui arrive";
    }


    public String generateMessageDepart() {
        /*
         * to do chager la signature et l'implémentation du méthode
         */
        return "depart utilisateur";
    }

    public String createTicket(Declaration declaration, Zone zone, Organisation organisation) {


        TicketUserCreationDataBean ticketdata;

        String key = "null";
        String description = "";
        String summary = "";
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
        summary = "Depart : commercial " + organisation.getNomOrganisation() + " - " + zone.getNomZone() + " : " + declarationDataBean.getFirstName() + " " + declarationDataBean.getLastName();
        description = departDescriptionTicket(declaration, declarationDataBean);

        String u;
        JSONObject reslutExecuteService;
        String ticketKey;
        String res;
        try {
            ticketdata = new TicketUserCreationDataBean(key, description, summary, declaration.getUidCreateur());
            JSONObject data = JSONObject.fromObject(ticketdata);

            u = GestusrConstants.PREFIX_URL_CREATE_TICKET + "" + URLEncoder.encode(data.toString(), "UTF-8");
            logger.debug(u);
            URL url = new URL(u);
            URLConnection connection = (URLConnection) url.openConnection();
            InputStream i = connection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(i));
            StringBuffer s = new StringBuffer();
            String line;
            boolean testFind = false;
            while ((line = br.readLine()) != null) {
                reslutExecuteService = JSONObject.fromObject(line);
                res = reslutExecuteService.get("result").toString();
                ticketKey = reslutExecuteService.get("message").toString();
                if (StringUtils.equalsIgnoreCase(res, "true")) {
                    logger.info("Ticket created with key " + ticketKey);
                    declaration.setJiraTicket(ticketKey);
                    return ticketKey;
                } else {
                    logger.error("Errror while creating Ticket");
                    logger.error(ticketKey);

                }
            }

        } catch (Exception e) {
            logger.error("Errror while calling the webservice of ticket creation");
            logger.error(e.getMessage());
            e.printStackTrace();
        }
        return null;
    }


}
