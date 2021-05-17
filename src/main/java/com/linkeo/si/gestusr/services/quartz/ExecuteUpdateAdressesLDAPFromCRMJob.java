package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.utils.Utils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.List;

/**
 * Created by tvillard on 16/09/2015.
 */
public class ExecuteUpdateAdressesLDAPFromCRMJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            PeopleDao peopleDao = GestusrContext.getApplicationContext(context).getBean(PeopleDao.class);
            CrmUtilisateurDao crmUtilisateurDao = GestusrContext.getApplicationContext(context).getBean(CrmUtilisateurDao.class);
            if (peopleDao != null && crmUtilisateurDao != null) {
                List<CrmUtilisateur> allUsers = crmUtilisateurDao.findActivesUsers();
                for (CrmUtilisateur user : allUsers) {
                    try {
                        People people = Utils.ldapGetPeopleByUid(peopleDao, user.getUidUtilisateur());
                        if (people != null && people.isActive()) {
                            people.setCity(user.getVille());
                            people.setPostalCode(user.getCodePostal());
                            people.setStreet(user.getAdresse());
                            peopleDao.updateUser(people);
                        }
                    } catch (Exception e) {
                        //do nothing
                    }
                }
            } else {
                log.error("Error while extracting Service PeopleDao or CrmUtilisateurDao  ");
            }

        } catch (Exception e) {
            log.error("Exception occurred", e);
        }
    }

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }
}
