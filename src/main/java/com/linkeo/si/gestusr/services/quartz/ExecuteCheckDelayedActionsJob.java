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
	                    Date dateDepartLinkeo = null;
	                    // try to parse only date part
	                    if (StringUtils.equals(StringUtils.mid(StringUtils.left(leavingDate, 10), 4, 1), "-")) {
		                    dateDepartLinkeo = DateUtils.parseDate(StringUtils.left(leavingDate, 10), "yyyy-MM-dd");
		                    if (dateDepartLinkeo != null) {
			                    log.debug("[Declaration#" + declaration.getId() + "] dateDepartLinkeo:" + DateUtils.formatDate(dateDepartLinkeo) + " (parsed from '" + StringUtils.left(leavingDate, 10) + "')");
		                    }
	                    }
	                    if (dateDepartLinkeo == null) {
		                    dateDepartLinkeo = DateUtils.parseDate(leavingDate, "yyyy-MM-dd'T'HH:mm:ssz");
		                    if (dateDepartLinkeo == null) {
			                    // it seems that the date is not formatted properly. Let's try with predefined formats...
			                    dateDepartLinkeo = DateUtils.parseDate(leavingDate);
		                    }
		                    if (dateDepartLinkeo != null) {
			                    log.debug("[Declaration#" + declaration.getId() + "] dateDepartLinkeo:" + DateUtils.formatDate(dateDepartLinkeo) + " (parsed from '" + leavingDate + "')");
		                    }
	                    }
                        // On programme les actions à TO DO à J+1 après la date de départ
                        if (dateDepartLinkeo != null) {
	                        dateDepartLinkeo = DateUtils.addDays(dateDepartLinkeo, 1);
	                        Date currentDate = new Date();
	                        if (dateDepartLinkeo.compareTo(currentDate) <= 0) {
		                        log.debug("[Declaration#" + declaration.getId() + "] dateDepartLinkeo <= currentDate ==> actions:DELAYED->TODO");
		                        //La date de départ est antérieure à la date actuelle, les actions peuvent être lancées
		                        List<Action> actions = actionService.findDelayedActionsOfDeclaration(declaration);
		                        for (Action action : actions) {
			                        actionService.updateActionState(action.getId(), Actionstate.TODO.toString());
		                        }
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
