package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.HashMap;
import java.util.List;

/**
 * Created by tvillard on 16/09/2015.
 */
public class ExecuteCheckDeclarationsToValidateJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        try {

            DeclarationService declarationService = GestusrContext.getApplicationContext(context).getBean(DeclarationService.class);

            if (declarationService != null) {
                List<Declaration> declarationsToValidate = declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.A_VALIDER);
                if (!declarationsToValidate.isEmpty()) {
                    String emailSupport = GestusrConstants.EMAIL_SUPPORT;
                    if (!CoreUtils.isEnvProd()) {
                        emailSupport = GestusrConstants.EMAIL_DEV;
                    }
                    HashMap<String, String> messageDeclarationsValidation = Utils.generateMessageDeclarationsValidationBodyToSupport();

                    String env = (!CoreUtils.isEnvProd() ? "-" + CoreUtils.getExecEnv() : "");
                    Utils.sendEmail(GestusrConstants.EMAIL_SUPPORT, emailSupport, String.format(messageDeclarationsValidation.get("subject"), env), messageDeclarationsValidation.get("body"));
                }
            } else {
                log.error("Error while extracting Service declarationService");
            }

        } catch (Exception e) {
            log.error("Exception occurred", e);
        }
    }

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }
}
