package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.Date;
import java.util.List;

/**
 * Created by tvillard on 11/09/2015.
 */
public abstract class AbstractExecuteJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private int minPriority = 0;

    protected abstract List<Declaration> getDeclarationsEnCours(DeclarationService declarationService, JobExecutionContext context);

    @Autowired
    private PeopleDao peopleDao;

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            ActionService actionService = GestusrContext.getApplicationContext(context).getBean(ActionService.class);
            DeclarationService declarationService = GestusrContext.getApplicationContext(context).getBean(DeclarationService.class);
            if (actionService != null && declarationService != null) {
                minPriority = 0;
                List<Declaration> declarationEncours = getDeclarationsEnCours(declarationService, context);
                for (Declaration declaration : declarationEncours) {
                    List<Action> actions = actionService.findUnfinishedActionsOfDeclaration(declaration);
                    int compteur = 0;
                    boolean hasError = false;
                    boolean delayed = false;
                    for (Action action : actions) {

                        if (action.getEtat().equals(Actionstate.DELAYED.toString())) {
                            delayed = true;
                            break;
                        }

                        compteur++;

                        if (!delayed && (!hasError || (hasError && action.getPriorite() == minPriority))) {
                            Class<AbstractAction> act = (Class<AbstractAction>) Class.forName(action.getType());
                            AbstractAction actionManager = GestusrContext.getApplicationContext(context).getBean(act);
                            log.info("Begin action " + actionManager.getClass().getSimpleName() + " for declaration#" + declaration.getId());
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

                    if (delayed) {
                        log.info("Declaration#" + declaration.getId() + " is delayed. Ignoring.");
                        continue;
                    }

                    //Les infos de la declaration ont peut etre ete modifiées, on refresh l'objet
                    declarationService.getHibernateTemplate().refresh(declaration);
                    /*
                     * update Ticket if we enter  to the loop
                     */
                    if (compteur > 0 && declaration.getJiraTicket() != null) {
                        JiraClientConnector jiraClientConnector = GestusrContext.getApplicationContext(context).getBean(JiraClientConnector.class);
                        Utils.updateDescriptionOfTicket(declaration, actionService, peopleDao, jiraClientConnector);
                    }

                    if (!hasError) {
                        declaration.setState(DeclarationState.TRAITEE.toString());
                        declaration.setDateTraitement(new Date());
                        declarationService.update(declaration);
                        log.info("State of declaration#" + declaration.getId() + " changed to " + DeclarationState.TRAITEE.toString());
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
