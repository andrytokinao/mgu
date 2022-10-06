package com.linkeo.si.gestusr.services.quartz;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.Utils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by tvillard on 30/11/2015.
 */
public class SendMailsForDepartsJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PeopleDao peopleDao;

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            DeclarationService declarationService = GestusrContext.getApplicationContext(context).getBean(DeclarationService.class);
            List<Declaration> declarations = declarationService.getDeclarationsDepartOfLastMonth();
            if (!declarations.isEmpty()) {
                StringBuilder builder = new StringBuilder();
                builder.append("Voici la liste des personnes parties depuis le mois dernier : \n\n");
                for (Declaration declaration : declarations) {
                    People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                    if (people == null) {
                        log.error("Error  when execute SendMailsForDepartsJob: uid user " + declaration.getUidUser() + " n'existe pas dans LDAP");
                        return;
                    }
                    builder.append(people.getFirstName());
                    builder.append(" ");
                    builder.append(people.getLastName());
                    builder.append(" : ");
                    Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                    DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                    builder.append(DateFormat.getDateInstance().format(declarationDataBean.getDateLeavingLinkeo()));
                    builder.append("\n\n");
                }
                builder.append("Cordialement,\n\n");
//                i didn't modify it because the mail sender is disabled
                builder.append("L'équipe Support");
                Date currentDate = new Date();
                java.util.Calendar cal1 = java.util.Calendar.getInstance();
                cal1.setTime(currentDate);
                String currentMonth = new DateFormatSymbols().getMonths()[cal1.get(Calendar.ERA)];
                // XXX why is this disabled ???
              //  Utils.sendEmail(GestusrConstants.EMAIL_RH, "", "Départs du mois de " + currentMonth, builder.toString());
            }

        } catch (Exception e) {
            log.error("Exception occurred", e);
        }
    }
}
