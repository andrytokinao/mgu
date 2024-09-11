package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.LdapMembersService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

import static com.linkeo.si.gestusr.services.RestCasClientService.logger;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanPays;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class SiapcCrmUtilisateurCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanPays, GestusrConstants.declarationDataBeanJob};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private JobsDao jobsDao;

    @Autowired
    LdapMembersService ldapMembersService;

    @Autowired
    private LdapTemplate ldapTemplate;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private JobService jobService;

    @Override
    public void execute() {
        String lastName;
        String firsName;
        log.info("begin execution  action " + this.getClass().getName());
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null && declaration.getUidUser() != null) {
            People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (people == null) {
                message = "Error  when execute addCrmUtilisateur: uid user " + declaration.getUidUser() + " does not exist in LDAP";
                log.error(getLogMessage());
                result = false;
                return;
            }
            Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
            if (jobByName.isCrmUser()) {
                CrmUtilisateur crmUtilisateur = new CrmUtilisateur();
                crmUtilisateur.setUidUtilisateur(people.getUid());
                try {
                    lastName = people.getLastName();
                    firsName = people.getFirstName();

                    crmUtilisateur.setLastName(lastName);
                    crmUtilisateur.setFirstName(firsName);
                    crmUtilisateur.setPseudoUtilisateur(firsName + " " + lastName);

                    int idZone = getDataBeanZone(jsonObject);
                    if (idZone > 0) {
                        crmUtilisateur.setIdZone(idZone);
                    }

                    List<Jobs> jobs = Utils.ldapFindJob(jobsDao, jobService, ldapMembersService, getDataBeanJob(jsonObject), idZone);
                    String crmRoles = Utils.getCrmRolesFromJobs(jobs);
                    if(StringUtils.isNotBlank(crmRoles)){
                        crmUtilisateur.setRoles(crmRoles);
                    }
                    String telNumber = getDataBeanTelLinkeo(jsonObject);
                    if (StringUtils.isNotBlank(telNumber)) {
                        crmUtilisateur.setMobile(telNumber);
                    }
                    String zip = getDataBeanZip(jsonObject);
                    if (StringUtils.isNotBlank(zip)) {
                        crmUtilisateur.setCodePostal(zip);
                    }
                    String address = getDataBeanAddress(jsonObject);
                    if (StringUtils.isNotBlank(address)) {
                        crmUtilisateur.setAdresse(address);
                    }
                    String city = getDataBeanCity(jsonObject);
                    if (StringUtils.isNotBlank(city)) {
                        crmUtilisateur.setVille(city);
                    }
                    String email = getDataBeanLinkeoEmail(jsonObject);
                    if (StringUtils.isNotBlank(email)) {
                        crmUtilisateur.setEmail(email);
                    }
                    String pays = getDataBeanPays(jsonObject);
                    if (StringUtils.isNotBlank(pays)) {
                        crmUtilisateur.setPays(pays);
                    }

                    crmUtilisateur.setActif((byte) 1);
                    try {
                        crmUtilisateurDao.save(crmUtilisateur);
                        result = true;
                        message = "Execute add user to siApc - CrmUtilisateur : success";
                    } catch (Exception e) {
                        message = "Error  when execute addCrmUtilisateur: " + e.getMessage();
                        log.error(getLogMessage(), e);
                        result = false;
                    }

                } catch (Exception e) {
                    message = "Error getting uidUser when executing " + this.getClass().getName() + ": " + e.getMessage();
                    log.error(getLogMessage(), e);
                    result = false;
                }
            } else {
                message = "SiapcCrmUtilisateurCreation : Skipping : uid#" + declaration.getUidUser() + " non-crm user";
                result = true;
            }
        } else {
            message = "Error getting declaration";
            log.error(getLogMessage());
            result = false;
        }
    }

}
