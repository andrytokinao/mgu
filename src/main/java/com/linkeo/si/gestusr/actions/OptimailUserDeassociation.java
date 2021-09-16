package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.optimail.dao.UserGroupDao;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class OptimailUserDeassociation extends AbstractAction implements CreateUserAction, UpdateUserAction, DepartUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 35;

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanIdBureau,
            GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanJob};

    @Autowired
    private UserGroupDao userGroupDao;

    @Override
    public void execute() {
        log.info("begin execution action OptimailUserDeassociation");
        //remove the user of all groups in optimails
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            String mailUser = jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString();
            if (StringUtils.isNotEmpty(mailUser)) {
                ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                String idUser = rpcOptimail.getIdUserByEmail(mailUser);
                if (idUser.isEmpty()) {
                    message = "OptimailUserDeassociation : failure: adress: " + mailUser + " does not exist in Optimail";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                String idBureau = jsonObject.get(GestusrConstants.declarationDataBeanIdBureau).toString();
                // Toujours garder l'ancienne groupe dans le cas où t'utilisateur sera assigée au bureau virtuelle
                if (idBureau.equalsIgnoreCase("null") || !idBureau.equalsIgnoreCase(Utils.OFFICE_VIRTUAL.toString())) {
                    userGroupDao.removeUserFromAllGroups(Integer.parseInt(idUser));
                }
                message = "OptimailUserDeassociation: Remove mail " + mailUser + " from all Groups";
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
