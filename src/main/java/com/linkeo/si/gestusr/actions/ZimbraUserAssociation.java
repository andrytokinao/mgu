package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientZimbraService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.zimbra.entity.ClassOfService;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Hashtable;

import static com.linkeo.si.gestusr.utils.Utils.*;


@Repository
public class ZimbraUserAssociation extends AbstractAction implements CreateUserAction, UpdateUserAction, DepartUserAction {
    @Autowired
    private ClientZimbraService clientZimbraService;
    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private DeclarationService declarationService;

    private String[] params = {GestusrConstants.declarationDataBeanId, GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanIdBureau, GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanMailRedirection, GestusrConstants.declarationUidResponsableOrRemplacant, GestusrConstants.declarationDataBeanUid};
    private final int priority = 45;
    // Gestion des utilisateurs et politique de stockage via Class-of-Service (CoS)
    // Le regroupement de comptes dans un COS spécifique vous permet de mettre à jour ou de modifier les fonctionnalités(fonctionnalité de messagerie, le quota de boîte aux lettres, purge les messages tous les 60 jours, etc.) du compte en masse.

    /*      Dans MGU, je connais le groupe où il appartient le nouveau utilisateur déclaré sur MGU:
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
            23	Tunisia : Teleop	CA	7	1 */
    @Override
    public void execute() throws Exception {
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            jsonObject = Utils.changeDateFormat(jsonObject);
            DeclarationDataBean beanDeclaration = Utils.convertToDeclarationBean(jsonObject);
            Declaration declaration = declarationService.findDeclarationByIdCreate(this.idDeclaration);

            People user = Utils.isDepartDeclaration(declaration)
                    ? formerPeopleDao.findByUid(declaration.getUidUser())
                    : peopleDao.findByUid(declaration.getUidUser());

            String firstName = user.getFirstName();
            String lastName = user.getLastName();
            String uidDeclared = declaration.getUidUser();
            String password = user.getUserpassword();
            String email = beanDeclaration.getLinkeoMail();

            //mail pour le test zim.testlinkeo.com
            if (!CoreUtils.isEnvProd())
                if (email.contains("linkeo.com")) {
                    email = email.replace("linkeo.com", ZIMBRA_DOMAIN_TEST.trim());
                }
            beanDeclaration.setFirstName(firstName);
            beanDeclaration.setLastName(lastName);
            beanDeclaration.setUid(uidDeclared);
            beanDeclaration.setPassword(password);
            beanDeclaration.setLinkeoMail(email);

            if (Utils.isAddDeclaration(declaration)) {
                ClassOfService cos = clientZimbraService.cosUser(beanDeclaration.getJob());
                clientZimbraService.updateAccountZimbra(peopleDao, cos, beanDeclaration, beanDeclaration.getLinkeoMail());

                //Mettre à jour la liste de diffusion MailZimbra
                if (clientZimbraService.updateAccountZimbra(peopleDao, cos, beanDeclaration, beanDeclaration.getLinkeoMail())) {
                    message = "Success";
                    result = true;
                }
            } else {
                if (Utils.isDepartDeclaration(declaration)) {
                    Hashtable<String, String> infoUsers = new Hashtable<>();
                    String emailRedirection = clientZimbraService.findEmailRedirectAccount(beanDeclaration.getUidResponsableOrRemplacant(), declaration.getUidUser());
                    infoUsers.put("password_account", user.getUserpassword());
                    infoUsers.put("quota_bytes_storage_account", "0");
                    if (emailRedirection != null) {
                        infoUsers.put("mail_redirect_account", emailRedirection);
                    }

                    ClientZimbraService.updateListDiffusion(ZIMBRA_DOMAIN_TEST, email);
                    String uidZimbraUser = getNameFromMail(email);
                    boolean isProcessSuccess = clientZimbraService.updateAccountZimbraOfDeparture(uidZimbraUser, infoUsers);
                    log.debug(isProcessSuccess ? "Process to update account is success" : "Process to update account is failed");
                    if (isProcessSuccess) {
                        message = "Process to update account is success";
                        result = true;
                    }
                } else {
                    ClassOfService newCos = clientZimbraService.cosUser(beanDeclaration.getJob());
                    boolean isDeclarationUpdated = clientZimbraService.updateAccountZimbra(peopleDao, newCos, beanDeclaration, email);
                    if (isDeclarationUpdated) {
                        log.debug("Information user is updated: {}", beanDeclaration);
                        message = "Information user is updated";
                        result = true;
                    }
                }
            }
        } catch (Exception exception) {
            log.error("Process to create/update/delete action account zimbra is failed: {}", exception.getMessage());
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
