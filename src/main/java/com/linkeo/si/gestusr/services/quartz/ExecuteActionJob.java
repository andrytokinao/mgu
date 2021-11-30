package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import org.quartz.InterruptableJob;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.StatefulJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ExecuteActionJob extends AbstractExecuteJob implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    protected List<Declaration> getDeclarationsEnCours(DeclarationService declarationService, JobExecutionContext context) {
        return declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.EN_COURS, true);
    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        log.debug("begin execution User Creation Job quartz");
        super.executeInternal(context);
    }
}
