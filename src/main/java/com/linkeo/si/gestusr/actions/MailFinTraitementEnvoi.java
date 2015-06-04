package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.stereotype.Repository;

import java.io.UnsupportedEncodingException;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class MailFinTraitementEnvoi extends AbstractAction implements  CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private final int   priority = 90;
    private String[] params={} ;
    public  String[] getParams() {
        return params;
    }

    @Inject
    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration=idDeclaration;
        this.donneesAction=jsonParameters;
    }

    @Override
    public void execute() {
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        Properties props = new Properties();
        props.setProperty("mail.smtp.host", "localhost");
        Session session = Session.getDefaultInstance(props, null);
        Declaration declaration= declarationService.findDeclarationById(idDeclaration);
        if(declaration!=null){
            try{
                People manager= peopleDao.findByUid(declaration.getUidCreateur());
                String msgBody =GestusrConstants.MESSAGE_FIN_TRAITEMENT;
                try {
                    Message msg = new MimeMessage(session);
                    msg.setFrom(new InternetAddress(GestusrConstants.EMAIL_EXPEDITEUR));
                    msg.addRecipient(Message.RecipientType.TO,
                            new InternetAddress(manager.getEmail()));
                    msg.setSubject(GestusrConstants.MESSAGE_FIN_TRAITEMENT_SUBJECT);
                    msg.setText(msgBody);
                    Transport.send(msg);
                    log.info("Send Mail fin Traitement : success");
                    message="Send Mail fin Traitement : success";
                    result=true;
                } catch (AddressException e) {
                    log.error("Errror while executing  MailFainTraitement : "+e.getMessage());
                    message="Errror while executing  MailFainTraitement : "+e.getMessage();
                    log.error(e.getMessage());
                    result=false;
                } catch (MessagingException e) {
                    log.error("Errror while executing  MailFainTraitement : "+e.getMessage());
                    message="Errror while executing  MailFainTraitement : "+e.getMessage();
                    log.error(e.getMessage());
                     result=false;
                }
            } catch(NameNotFoundException e){
                log.error("Errror while executing  MailFainTraitement :  Poeple with uid "+ declaration.getUidCreateur()+" not found");
                message="Errror while executing  MailFainTraitement :  Poeple with uid "+ declaration.getUidCreateur()+" not found";
                result=false;
            }

        } else{
            log.error("Errror while executing  MailFainTraitement :  declaration with id = "+declaration.getId()+"not found");
            //log.error(e.getMessage());
            message="Errror while executing  MailFainTraitement :  declaration with id = "+declaration.getId()+"not found";
            result=false;
        }


    }

    @Override
    public int  getPriority(){
        return this.priority;
    }


}
