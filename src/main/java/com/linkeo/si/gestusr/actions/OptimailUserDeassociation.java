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

import java.util.Date;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

@Repository
public class OptimailUserDeassociation extends AbstractAction implements CreateUserAction, UpdateUserAction, DepartUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 35;

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanIdBureau,
            GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanZone};

    @Autowired
    private UserGroupDao userGroupDao;

    @Override
    public void execute() {
        log.info("begin execution action OptimailUserDeassociation");
        //remove the user of all groups in optimails
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            String mailUser = getDataBeanLinkeoEmail(jsonObject);
            Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);

            if (StringUtils.isNotEmpty(mailUser)) {
                ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                String idUser = rpcOptimail.getIdUserByEmail(mailUser);
                if (StringUtils.isNotBlank(idUser)) {
                    int idBureau = getDataBeanIdBureau(jsonObject);
                    // Toujours garder l'ancienne groupe dans le cas où t'utilisateur sera assigée au bureau virtuelle
                    if (idBureau == 0 || idBureau != Utils.OFFICE_VIRTUAL) {
                        userGroupDao.removeUserFromAllGroups(Integer.parseInt(idUser));
                    }
                    message = "OptimailUserDeassociation: Remove mail " + mailUser + " from all Groups";
                    result = true;
                } else if (StringUtils.isBlank(idUser) && leavingDate != null) {
                    message = "OptimailUserDeassociation: Skipping. Warning: The Optimail account does not exist for the email address " + mailUser;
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
