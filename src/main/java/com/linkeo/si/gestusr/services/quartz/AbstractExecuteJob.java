package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.Utils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.web.context.WebApplicationContext;

import java.util.Date;
import java.util.List;

/**
 * Created by tvillard on 11/09/2015.
 */
public abstract class AbstractExecuteJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private int minPriority = 0;

    protected abstract List<Declaration> getDeclarationsEnCours(DeclarationService declarationService, JobExecutionContext context);

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            DeclarationService declarationService = CoreUtils.getTapestryService((WebApplicationContext) GestusrContext.getApplicationContext(context), DeclarationService.class);
            declarationService.clear();
            ActionService actionService = CoreUtils.getTapestryService((WebApplicationContext) GestusrContext.getApplicationContext(context), ActionService.class);
            actionService.clear();
            if (declarationService != null && actionService != null) {
                List<Declaration> declarationEncours = getDeclarationsEnCours(declarationService, context);
                for (Declaration declaration : declarationEncours) {
                    List<Action> actions = actionService.findUnfinishedActionsOfDeclaration(declaration);
                    int compteur = 0;
                    boolean hasError = false;
                    for (Action action : actions) {

                        compteur++;

                        if (!hasError || (hasError && action.getPriorite() == minPriority)) {
                            Class<AbstractAction> act = (Class<AbstractAction>) Class.forName(action.getType());
                            AbstractAction actionManager = GestusrContext.getApplicationContext(context).getBean(act);
                            actionManager.init(declaration.getId(), action.getDonnees());
                            actionManager.execute();
                            action.setMessage(actionManager.getExecussionMessage());
                            if (actionManager.getExecutionResult()) {
                                actionService.updateActionState(action.getId(), Actionstate.DONE.toString());
                            } else {
                                actionService.updateActionState(action.getId(), Actionstate.ERROR.toString());
                                hasError = true;
                                minPriority = action.getPriorite();
                            }
                        }
                    }
                    /*
                     * update Ticket if we enter  to the loop
                     */
                    if (compteur > 0 && declaration.getJiraTicket() != null) {
                        actionService.clear();
                        Utils.updateDescriptionOfTicket(declaration, actionService);
                    }

                    if (!hasError) {
                        declaration.setState(DeclarationState.TRAITEE.toString());
                        declaration.setDateTraitement(new Date());
                        declarationService.updateDeclaration(declaration);
                        log.info("State of declaration changed to " + DeclarationState.TRAITEE.toString());
                    }
                }
            } else {
                log.error("Error while extracting Service declarationService or actionService  ");
            }

        } catch (Exception e) {
            log.error("Exception occurred", e);
        }
    }
}
