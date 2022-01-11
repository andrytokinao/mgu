package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.Date;
import java.util.List;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanDateBeginLinkeo;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanDateLeavingLinkeo;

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
            Date currentDate = new Date();
            if (declarationService != null && actionService != null) {
                List<Declaration> declarationEncours = declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS, true);
                for (Declaration declaration : declarationEncours) {
                    JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
                    Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                    if (leavingDate != null) {
                        // On programme les actions à TO DO à J+1 après la date de départ
                        leavingDate = DateUtils.addDays(leavingDate, 1);
                        if (!leavingDate.after(currentDate)) {
                            log.debug("[Declaration#" + declaration.getId() + "] dateDepartLinkeo <= currentDate ==> actions:DELAYED->TODO");
                            //La date de départ est antérieure à la date actuelle, les actions peuvent être lancées
                            List<Action> actions = actionService.findDelayedActionsOfDeclaration(declaration);
                            for (Action action : actions) {
                                actionService.updateActionState(action, Actionstate.TODO.toString());
                            }
                        }
                    }
                }

                }
            // Déclaration pour l'envoie des accès par mails
            Declaration declaration = declarationService.findById(Utils.ID_DECLARATION_SENDING_ACCESS);
            if (declaration != null) {
                List<Action> actions = actionService.findUnfinishedActionsOfDeclaration(declaration);
                for (Action action : actions) {
                    JSONObject jsonObject = JSONObject.fromObject(action.getDonnees());
                    Date dateBeginLinkeo = getDataBeanDateBeginLinkeo(jsonObject);
                    if (dateBeginLinkeo != null && dateBeginLinkeo.before(currentDate)) {
                        log.debug("[Action#" + declaration.getId() + "] dateBeginLinkeo => currentDate ==> actions:DELAYED->TODO");
                        action.setEtat(Actionstate.TODO.toString());
                        action.setPriorite(0);
                        actionService.update(action);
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
