package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.collections.CollectionUtils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExecuteCheckDeclarationsToSkipped extends QuartzJobBean implements StatefulJob, InterruptableJob {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {
            log.info("Execute ExecuteCheckDeclarationsToSkipped");
            DeclarationService declarationService = GestusrContext.getApplicationContext(context).getBean(DeclarationService.class);
            ActionService actionService = GestusrContext.getApplicationContext(context).getBean(ActionService.class);
            if (declarationService == null && actionService == null)
                return;
            List<Declaration> declarationEnCours = declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.EN_COURS, false);
            if (declarationEnCours == null) {
                declarationEnCours = new ArrayList<>();
            }
            declarationEnCours.addAll(declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS, false));
            if (CollectionUtils.isEmpty(declarationEnCours))
                return;
            Date today = new Date();
            for (Declaration declaration : declarationEnCours) {
                if (declaration != null) {
                    if (today.after(declaration.getDateCreation()) && DateUtils.getElapsedMonths(today, declaration.getDateCreation()) >= Utils.SKIP_MONTH_TREATMENT) {
                        log.info("Begin processing Declaration#" + declaration.getId());
                        declaration.setState(DeclarationState.SKIPPED.toString());
                        declarationService.update(declaration);
                        List<Action> actions = actionService.findAllActionsOfDeclaration(declaration);
                        for (Action action : actions) {
                            if (action != null) {
                                if (action.getEtat().equals(Actionstate.TODO.toString()) || action.getEtat().equals(Actionstate.ERROR.toString())) {
                                    actionService.updateActionState(action, Actionstate.SKIPPED.toString());
                                    log.info("Action#" + action.getId() + " skipped: The treatment duration of the declaration#" + declaration.getId() + " is more than " + Utils.SKIP_MONTH_TREATMENT + "  months");
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error while executing ExecuteCheckDeclarationsToSkipped ", e);
        }

    }

    @Override
    public void interrupt() throws UnableToInterruptJobException {
    }
}
