package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailGroups;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.optimail.dao.EmailGroupsDAO;
import com.linkeo.si.gestusr.hibernate.optimail.dao.GroupsDao;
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
import java.util.List;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

@Repository
public class OptimailUserAssociation extends AbstractAction implements CreateUserAction, UpdateUserAction, DepartUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanJob,
            GestusrConstants.declarationDataBeanIdBureau, GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanZone};
    private final int priority = 43;

    @Autowired
    private JobService jobService;

    @Autowired
    private EmailGroupsService emailGroupsService;

    @Autowired
    private EmailGroupsDAO emailGroupsDAO;

    @Autowired
    private UserGroupDao userGroupDao;

    @Autowired
    private GroupsDao groupsDao;

    @Override
    public void execute() {
        log.info("begin execution action OptimailUserAssociation");
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            String mailUser = getDataBeanLinkeoEmail(jsonObject);
            Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);

            String jobName = getDataBeanJob(jsonObject);
            if (StringUtils.isNotEmpty(mailUser)) {
                ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                String strIdUser = rpcOptimail.getIdUserByEmail(mailUser);
                log.info("id_user: "+strIdUser);
                StringBuilder groupUser = new StringBuilder();
                int idUser = 0;

                try {
                    idUser = Integer.parseInt(strIdUser);
                } catch (Exception ignored) {
                }

                if (idUser > 0) {
                    if (leavingDate != null) {
                        UserGroup userGroup = new UserGroup(idUser, Utils.GROUPS_DEPART_OPTIMAIL);
                        userGroupDao.save(userGroup);
                        groupUser.append(Utils.GROUPS_DEPART_OPTIMAIL);
                        groupUser.append(",");
                    } else {
                        if (StringUtils.isNotEmpty(jobName)) {
                            int idBureau = getDataBeanIdBureau(jsonObject);
                            int idZone = getDataBeanZone(jsonObject);
                            Job jobUser = jobService.findByName(jobName);

                            if (jobUser == null) {
                                message = "OptimailUserAssociation : failure: jobName: " + jobName + " unknown jobName";
                                log.error(getLogMessage());
                                result = false;
                                return;
                            }
                            if (StringUtils.isNotBlank(jobUser.getGroupsDefaultIds())) {
                                userGroupDao.saveUserGroups(idUser, jobUser.getGroupsDefaultIds());
                                groupUser.append(jobUser.getGroupsDefaultIds());
                                groupUser.append(",");
                            }

                            if(jobUser.getIdJob() != null){
                                List<EmailGroups> emailGroupsList = emailGroupsDAO.getEmailGroupsByIdJob(jobUser.getIdJob());
                                if(!emailGroupsList.isEmpty()){
                                    for(EmailGroups emailGroups : emailGroupsList){
                                        if(StringUtils.isNotEmpty(emailGroups.getEmailGroupsIds())){
                                            userGroupDao.saveUserGroups(idUser, emailGroups.getEmailGroupsIds());
                                            groupUser.append(emailGroups.getEmailGroupsIds());
                                            groupUser.append(",");
                                        }
                                    }
                                }
                            }
                            if (idBureau > 0) {
                                // groupe pour le bureau
                                EmailGroups emailGroupsBureau = emailGroupsService.findByBureau(idBureau);
                                if (emailGroupsBureau != null) {
                                    if (StringUtils.isNotBlank(emailGroupsBureau.getEmailGroupsIds())) {
                                        userGroupDao.saveUserGroups(idUser, emailGroupsBureau.getEmailGroupsIds());
                                        groupUser.append(emailGroupsBureau.getEmailGroupsIds());
                                        groupUser.append(",");
                                    }
                                }

                                // groupe spécifique pour le job et bureau
                                EmailGroups emailGroupsJobBureau = emailGroupsService.findByJobAndBureau(jobUser.getIdJob(), idBureau);
                                if (emailGroupsJobBureau != null) {
                                    if (StringUtils.isNotBlank(emailGroupsJobBureau.getEmailGroupsIds())) {
                                        userGroupDao.saveUserGroups(idUser, emailGroupsJobBureau.getEmailGroupsIds());
                                        groupUser.append(emailGroupsJobBureau.getEmailGroupsIds());
                                        groupUser.append(",");
                                    }
                                }
                            }

                            if (idZone > 0 && idBureau == 0) {
                                // Dans le cas où il n'y a pas de bureau dans la zone
                                EmailGroups emailGroupsZone = emailGroupsService.findByZone(idZone);
                                if (emailGroupsZone != null) {
                                    if (StringUtils.isNotBlank(emailGroupsZone.getEmailGroupsIds())) {
                                        userGroupDao.saveUserGroups(idUser, emailGroupsZone.getEmailGroupsIds());
                                        groupUser.append(emailGroupsZone.getEmailGroupsIds());
                                        groupUser.append(",");
                                    }
                                }

                                // groupe spécifique pour le job et zone
                                EmailGroups emailGroupsJobZone = emailGroupsService.findByJobAndZone(jobUser.getIdJob(), idZone);
                                if (emailGroupsJobZone != null) {
                                    if (StringUtils.isNotBlank(emailGroupsJobZone.getEmailGroupsIds())) {
                                        userGroupDao.saveUserGroups(idUser, emailGroupsJobZone.getEmailGroupsIds());
                                        groupUser.append(emailGroupsJobZone.getEmailGroupsIds());
                                        groupUser.append(",");
                                    }
                                }
                            }
                        }
                    }
                    String groupListString = groupsDao.getStringByIds(groupUser.toString());
                    message = "OptimailUserAssociation: Add mail " + mailUser + " to Optimail groups " + groupListString;
                    result = true;
                } else if (idUser == 0) {
                    message = "OptimailUserAssociation: Skipping. Warning: The Optimail account does not exist for the email address " + mailUser;
                    result = true;
                }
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
