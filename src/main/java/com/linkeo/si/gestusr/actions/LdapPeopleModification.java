package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientZimbraService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.zimbra.entity.ClassOfService;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import com.linkeo.si.gestusr.utils.SambaAccountFlags;

import java.util.Date;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;
import static com.linkeo.si.gestusr.utils.Utils.*;

/**
 * Created by tvillard on 11/09/2015.
 */
@Repository
public class LdapPeopleModification extends AbstractAction implements DepartUserAction, UpdateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 5;

    private String[] params = {GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanDescription,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanDateLeavingLinkeo,
            GestusrConstants.declarationDataBeanUidNumber, GestusrConstants.declarationDataBeanGidNumber, GestusrConstants.declarationDataBeanHomeDirectory};

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private ZoneDao zoneDao;

    @Autowired
    private ClientZimbraService clientZimbraService;

    @Override
    public void execute() {
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                message = "Error when executing LdapPeopleModification: declaration#" + idDeclaration + " not found";
                log.error(getLogMessage());
                result = false;
                return;
            }
            if (StringUtils.isEmpty(declaration.getUidUser())) {
                message = "Error when executing LdapPeopleModification: declaration#" + idDeclaration + " without uid";
                log.error(getLogMessage());
                result = false;
                return;
            }
            final People userToUpdate = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (userToUpdate == null) {
                message = "Error when executing LdapPeopleModification: user " + declaration.getUidUser() + " not found";
                log.error(getLogMessage());
                result = false;
                return;
            }
            Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
            if (leavingDate != null) {
                userToUpdate.setIsInactive(true);
                userToUpdate.setUserpassword(Utils.generatePasswordFromDeparture());
                userToUpdate.setSambaAcctFlags(SambaAccountFlags.DISABLED.getValue());
                People userFormer = Utils.ldapGetFormerPeopleByUid(formerPeopleDao, declaration.getUidUser());
                if (userFormer == null) {
                    //Attente de l'achèvement de la tache(Add in FormerPeople)
                    ExecutorService executor = Executors.newSingleThreadExecutor();
                    Callable<Void> task = new Callable<Void>() {
                        public Void call() throws Exception {
                            formerPeopleDao.addUser(userToUpdate);
                            return null;
                        }
                    };
                    try {
                        Future<Void> future = executor.submit(task);
                        future.get();
                        log.debug("Task: Add in FormerPeople DONE");
                    } catch (Exception e) {
                        e.printStackTrace();
                        message = "Error - Cannot add in LDAP";
                    } finally {
                        //Achèvement de la tache
                        executor.shutdown();
                    }
                } else{
                    formerPeopleDao.updateUser(userToUpdate);
                }
                peopleDao.removeUser(userToUpdate);
            } else {
                String lastName = getDataBeanLastName(jsonObject);
                String firstName = getDataBeanFirstName(jsonObject);
                userToUpdate.setLastName(lastName);
                userToUpdate.setFirstName(firstName);
                userToUpdate.setDisplayName(firstName + " " + lastName);

                String email = getDataBeanLinkeoEmail(jsonObject);
                if (StringUtils.isNotBlank(email)) {
                    userToUpdate.setEmail(email);
                }

                String telNumber = getDataBeanTelLinkeo(jsonObject);
                if (StringUtils.isNotBlank(telNumber)) {
                    userToUpdate.setTelephoneNumber(telNumber);
                }

                String description = getDataBeanDescription(jsonObject);
                if (StringUtils.isNotBlank(description)) {
                    userToUpdate.setDescription(description);
                }

                String zip = getDataBeanZip(jsonObject);
                if (StringUtils.isNotBlank(zip)) {
                    userToUpdate.setPostalCode(zip);
                }
                String address = getDataBeanAddress(jsonObject);
                if (StringUtils.isNotBlank(address)) {
                    userToUpdate.setStreet(address);
                }
                String city = getDataBeanCity(jsonObject);
                if (StringUtils.isNotBlank(city)) {
                    userToUpdate.setCity(city);
                }

                int idZone = getDataBeanZone(jsonObject);
                if (idZone > 0) {
                    Zone zone = zoneDao.findById(idZone);
                    if (zone != null) {
                        userToUpdate.setEmployeetype(zone.getIntituleZoneCommercial());
                    }
                }
                //      POSIXACCOUNT
                String uidNumber = getDataBeanUidNumber(jsonObject);
                if(StringUtils.isNotBlank(uidNumber)){
                    userToUpdate.setUidNumber(uidNumber);
                }

                String gidNumber = getDataBeanGidNumber(jsonObject);
                if(StringUtils.isNotBlank(gidNumber)){
                    userToUpdate.setGidNumber(gidNumber);
                }

                String homeDirectory = getDataBeanHomeDirectory(jsonObject);
                if(StringUtils.isNotBlank(homeDirectory)){
                    userToUpdate.setHomeDirectory(homeDirectory);
                }

                //      SAMBA
                String sambaSID = getDataBeanSambaSID(jsonObject);
                if (StringUtils.isNotBlank(sambaSID)) {
                    userToUpdate.setSambaSID(sambaSID);
                }

                String sambaAcctFlags = getDataBeanSambaAcctFlags(jsonObject);
                if (StringUtils.isNotBlank(sambaAcctFlags)) {
                    userToUpdate.setSambaAcctFlags(sambaAcctFlags);
                }

                String sambaDomainName = getDataBeanSambaDomainName(jsonObject);
                if (StringUtils.isNotBlank(sambaDomainName)) {
                    userToUpdate.setSambaDomainName(sambaDomainName);
                }

                String sambaNTPassword = getDataBeanSambaNTPassword(jsonObject);
                if (StringUtils.isNotBlank(sambaNTPassword)) {
                    userToUpdate.setSambaNTPassword(sambaNTPassword);
                }

                String sambaPrimaryGroupSID = getDataBeanSambaPrimaryGroupSID(jsonObject);
                if (StringUtils.isNotBlank(sambaPrimaryGroupSID)) {
                    userToUpdate.setSambaPrimaryGroupSID(sambaPrimaryGroupSID);
                }

                String sambaPwdLastSet = getDataBeanSambaPwdLastSet(jsonObject);
                if (StringUtils.isNotBlank(sambaPwdLastSet)) {
                    userToUpdate.setSambaPwdLastSet(sambaPwdLastSet);
                }
                peopleDao.updateUser(userToUpdate);

                DeclarationDataBean beanDeclaration = Utils.convertToDeclarationBean(jsonObject);
                beanDeclaration.setUid(userToUpdate.getUid());
                email = Utils.makeDomainFromEnv(CoreUtils.isEnvProd(), email);
                ClassOfService newCos = clientZimbraService.cosUser(beanDeclaration.getJob());
                clientZimbraService.updateAccountZimbra(peopleDao, newCos, beanDeclaration, email);
            }
            message = "Update user in ldap with uid=" + userToUpdate.getUid();
            result = true;

        } catch (Exception e) {
            message = "Error when executing LdapPeopleModification: " + e.getMessage();
            log.error(getLogMessage(), e);
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public String[] getParams() {
        return params;
    }
}

