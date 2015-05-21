package com.linkeo.si.gestusr.services.quartz;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.SiapCommercialCreation;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.DeclarationServiceImp;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.DeclarationState;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;


public class ExecuteActionJob extends QuartzJobBean implements StatefulJob,  InterruptableJob{
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private SiapCommercialCreation siapCommercialCreation;
    private DeclarationService declarationService;
    private ActionService actionService;

    private boolean hasError;

    private Class actionManager;
    private Action action;
    private List<Action> actions;
    private  int compteur;
    private int minPriority=0;
    private List<Declaration> declarationEncours ;
    @Override
	public void interrupt() throws UnableToInterruptJobException {

	}

	@Override
      protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {

            declarationService  = CoreUtils.getTapestryService((WebApplicationContext) GestusrContext.getApplicationContext(context), DeclarationService.class);
            actionService  = CoreUtils.getTapestryService((WebApplicationContext) GestusrContext.getApplicationContext(context), ActionService.class);

            if(declarationService!=null && actionService!=null){
                declarationEncours=declarationService.getInProgressDeclarations();
                for(Declaration declaration:declarationEncours){
                    actions=actionService.finActionsOfDeclaration(declaration);
                    compteur=0;
                    for(Action action:actions){
                     compteur++;
                       if(StringUtils.equals(action.getEtat(), Actionstate.ERROR.toString())){
                          hasError=true;
                          minPriority=action.getPriorite();
                         } else{
                                if(hasError==false || (hasError==true && action.getPriorite()==minPriority) ){
                                        Class<AbstractAction> act = (Class<AbstractAction>) Class.forName(action.getType());
                                        AbstractAction actionManager= GestusrContext.getApplicationContext(context).getBean(act);
                                        actionManager.execute();
                                        action.setMessage(actionManager.getExecussionMessage());
                                        if(actionManager.getExecutionResult()){
                                            action.setEtat(Actionstate.DONE.toString());
                                            if(hasError==true && compteur==actions.size()){
                                                declaration.setState(DeclarationState.TRAITEE.toString());
                                            }
                                        }  else {
                                            action.setEtat(Actionstate.ERROR.toString());
                                            hasError=true;
                                            minPriority=action.getPriorite();
                                        }
                                }

                         }
                   }
                }

            } else {
                log.error("Error while extracting Service declarationService or actionService  ");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
