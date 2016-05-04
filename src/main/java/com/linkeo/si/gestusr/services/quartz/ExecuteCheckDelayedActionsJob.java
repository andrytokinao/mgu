package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by tvillard on 16/09/2015.
 */
public class ExecuteCheckDelayedActionsJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            ActionService actionService = GestusrContext.getApplicationContext(context).getBean(ActionService.class);
            DeclarationService declarationService = GestusrContext.getApplicationContext(context).getBean(DeclarationService.class);
            if (declarationService != null && actionService != null) {
                List<Declaration> declarationEncours = declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS);
                for (Declaration declaration : declarationEncours) {
                    JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
                    String leavingDate = jsonObject.get(GestusrConstants.declarationDataBeanDateLeavingLinkeo).toString();
                    if (StringUtils.isNotBlank(leavingDate) && !StringUtils.equalsIgnoreCase(leavingDate, "null")) {
                        Date dateDepartLinkeo = DateUtils.parseDate(leavingDate, "yyyy-MM-dd'T'HH:mm:ssz");
                        if (dateDepartLinkeo == null) {
                            // it seems that the date is not formatted properly. Let's try with predefined formats...
                            dateDepartLinkeo = DateUtils.parseDate(leavingDate);
                        }
                        // On programme les actions à TO DO à J+1 après la date de départ
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(dateDepartLinkeo);
                        cal.add(Calendar.DATE, 1);
                        dateDepartLinkeo = cal.getTime();
                        Date currentDate = new Date();
                        if (dateDepartLinkeo.compareTo(currentDate) <= 0) {
	                        log.debug("[ExecuteCheckDelayedActionsJob Declaration#" + declaration.getId() + "] dateDepartLinkeo:" + DateUtils.formatDate(dateDepartLinkeo) + " <= currentDate:" + DateUtils.formatDate(currentDate) + " ==> actions:DELAYED->TODO");
                            //La date de départ est antérieure à la date actuelle, les actions peuvent être lancées
                            List<Action> actions = actionService.findDelayedActionsOfDeclaration(declaration);
                            for (Action action : actions) {
                                actionService.updateActionState(action.getId(), Actionstate.TODO.toString());
                            }
                        }
                    }
                }
            } else {
                log.error("Error while extracting Service declarationService or actionService  ");
            }

        } catch (Exception e) {
            log.error("Exception occurred", e);
        }
    }

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }
}
