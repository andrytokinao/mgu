package com.linkeo.si.gestusr.services.quartz;


import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.UnableToInterruptJobException;

import java.util.List;


/**
 * Created by tvillard on 14/09/2015.
 */
public class ExecuteModifyStateAction extends AbstractExecuteJob {


    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected List<Declaration> getDeclarationsEnCours(DeclarationService declarationService, JobExecutionContext context) {
        return declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS);
    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        log.debug("begin execution User Modification Job quartz");
        super.executeInternal(context);
    }
}


