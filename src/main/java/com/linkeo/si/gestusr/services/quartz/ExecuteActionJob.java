package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.SiapCommercialCreation;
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


public class ExecuteActionJob extends QuartzJobBean implements StatefulJob, InterruptableJob {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private SiapCommercialCreation siapCommercialCreation;
    private DeclarationService declarationService;
    private ActionService actionService;

    private boolean hasError;

    private Class actionManager;
    private Action action;
    private List<Action> actions;
    private int compteur;
    private int minPriority = 0;
    private List<Declaration> declarationEncours;

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        Utils utils = new Utils();
        try {
            log.debug("begin execution Job quartz");
            declarationService = CoreUtils.getTapestryService((WebApplicationContext) GestusrContext.getApplicationContext(context), DeclarationService.class);
            actionService = CoreUtils.getTapestryService((WebApplicationContext) GestusrContext.getApplicationContext(context), ActionService.class);

            if (declarationService != null && actionService != null) {
                declarationService.clear();
                declarationEncours = declarationService.getInProgressDeclarationsCreate();
                for (Declaration declaration : declarationEncours) {
                    actions = actionService.findActionsOfDeclaration(declaration);
                    compteur = 0;
                    hasError = false;
                    for (Action action : actions) {

                        compteur++;

                        if (hasError == false || (hasError == true && action.getPriorite() == minPriority)) {
                            Class<AbstractAction> act = (Class<AbstractAction>) Class.forName(action.getType());
                            AbstractAction actionManager = GestusrContext.getApplicationContext(context).getBean(act);
                            actionManager.init(declaration.getId(), action.getDonnees());
                            actionManager.execute();
                            action.setMessage(actionManager.getExecussionMessage());
                            if (actionManager.getExecutionResult()) {
                                action.setEtat(Actionstate.DONE.toString());
                            } else {
                                action.setEtat(Actionstate.ERROR.toString());
                                hasError = true;
                                minPriority = action.getPriorite();
                                minPriority = action.getPriorite();
                            }
                        }
                    }
                    /*
                     * update Ticket if we enter  to the loop
                     */
                    if (compteur > 0) {
                        utils.updateDescriptionOfTicket(declaration);
                    }

                    if (hasError == false) {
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
