package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailGroups;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.optimail.dao.UserGroupDao;
import com.linkeo.si.gestusr.hibernate.optimail.entities.UserGroup;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.EmailGroupsService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

@Repository
public class OptimailUserAssociation extends AbstractAction implements CreateUserAction, UpdateUserAction, DepartUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanJob,
            GestusrConstants.declarationDataBeanIdBureau, GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanZone};
    private final int priority = 45;

    @Autowired
    private JobService jobService;

    @Autowired
    private EmailGroupsService emailGroupsService;


    @Autowired
    private UserGroupDao userGroupDao;

    @Override
    public void execute() {
        log.info("begin execution action OptimailUserAssociation");
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            String mailUser = getDataBeanLinkeoEmail(jsonObject);
            int idBureau = getDataBeanIdBureau(jsonObject);
            int idZone = getDataBeanZone(jsonObject);
            String jobName = getDataBeanJob(jsonObject);
            if (StringUtils.isNotEmpty(mailUser) && StringUtils.isNotEmpty(jobName)) {
                ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                String idUser = rpcOptimail.getIdUserByEmail(mailUser);
                Job jobUser = jobService.findByName(jobName);
                if (idUser.isEmpty()) {
                    message = "OptimailUserAssociation : failure: adress: " + mailUser + " does not exist in Optimail";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                if (jobUser == null) {
                    message = "OptimailUserAssociation : failure: jobName: " + jobName + " unknown jobName";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                if (leavingDate != null) {
                    UserGroup userGroup = new UserGroup(Integer.parseInt(idUser), Utils.GROUPS_DEPART_OPTIMAIL);
                    userGroupDao.save(userGroup);
                } else {
                    userGroupDao.saveUserGroups(Integer.parseInt(idUser), jobUser.getGroupsDefaultIds());
                    if (idBureau > 0) {
                        // groupe pour le bureau
                        EmailGroups emailGroupsBureau = emailGroupsService.findByBureau(idBureau);
                        if (emailGroupsBureau != null) {
                            userGroupDao.saveUserGroups(Integer.parseInt(idUser), emailGroupsBureau.getEmailGroupsIds());
                        }

                        // groupe spécifique pour le job et bureau
                        EmailGroups emailGroupsJobBureau = emailGroupsService.findByJobAndBureau(jobUser.getIdJob(), idBureau);
                        if (emailGroupsJobBureau != null) {
                            userGroupDao.saveUserGroups(Integer.parseInt(idUser), emailGroupsJobBureau.getEmailGroupsIds());
                        }
                    }

                    if (idZone > 0 && idBureau == 0) {
                        // Dans le cas où il n'y a pas de bureau dans la zone
                        EmailGroups emailGroupsZone = emailGroupsService.findByZone(idZone);
                        if (emailGroupsZone != null) {
                            userGroupDao.saveUserGroups(Integer.parseInt(idUser), emailGroupsZone.getEmailGroupsIds());
                        }

                        // groupe spécifique pour le job et zone
                        EmailGroups emailGroupsJobZone = emailGroupsService.findByJobAndZone(jobUser.getIdJob(), idZone);
                        if (emailGroupsJobZone != null) {
                            userGroupDao.saveUserGroups(Integer.parseInt(idUser), emailGroupsJobZone.getEmailGroupsIds());
                        }
                    }
                }
                message = "OptimailUserAssociation: Add mail " + mailUser + " to Optimail groups";
                result = true;
            }
        } catch (Exception e) {
            message = "Error when executing " + this.getClass().getSimpleName() + ": " + e.getMessage();
            log.error(getLogMessage(), e);
            result = false;
        }
    }

    public String[] getParams() {
        return params;
    }

    public int getPriority() {
        return priority;
    }
}
