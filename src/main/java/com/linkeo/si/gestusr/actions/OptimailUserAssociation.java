package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailGroups;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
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

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;


// Ignorer avec Zimbra: EmailGroup => Class Of Service



/*
 Dans MGU, je connais le groupe où il appartient le nouveau utilisateur déclaré sur MGU:
id_user_groupe | nom | pays | organisation_ids | actif => Utiliser par MGU au moment de la déclaration soit arrivé soit départ.
    1	France: Equipe Commerciale	FR	12,14	1
    2	Canada: Equipe Commerciale	CA	7	1
    6	Mada: Equipe technique	MG		1
    3	US: Commercial Team	US	9	1
    7	Maurice: Equipe CDA	MU	13	1
    8	Canada: Equipe CDA	CA	7	1
    9	Maurice: Equipe RH	MU	13	1
    10	Maurice: Equipe Support Technique	MU	13	1
    11	Maurice: Equipe Prod	MU	13	1
    12	Maurice: Equipe Comptable	MU	13	1
    13	Maurice: Equipe Digital marketing	MU	13	1
    14	Canada: Traducteur	CA	7	1
    15	Canada: Equipe Prod	CA	7	1
    17	Canada: Equipe RH	CA	7	1
    18	Mada: Equipe CDA	MG		1
    19	Mada: Equipe rédacteur	MG		1
    20	Mada: Direction	MG		1
    21	Australie: Equipe commercial	AU	8	1
    22	Australie: Equipe CDA	AU	8	1
    23	Tunisia : Teleop	CA	7	1
job ldap => groupement des utilisateurs côté LDAP.
j.id_job | j.label_job  | j.intitule_job_ldap | j.job_name | j.job_actif | j.id_user_groupe | j.groups_default_ids
    33	CDA contrôleur qualité	TeamLeader Teleop Prospection Maurice	CONTROLEQUALITECDA_MAURICE	1	7	1376



 */

// Remplacer par le bean "ZimbraUserAssociation.java"
@Repository
public class OptimailUserAssociation extends AbstractAction {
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
