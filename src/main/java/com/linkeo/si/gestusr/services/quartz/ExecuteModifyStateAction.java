package com.linkeo.si.gestusr.services.quartz;


import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.web.context.WebApplicationContext;


/**
 * Created by wfarhat on 15/06/2015.
 */
public class ExecuteModifyStateAction extends QuartzJobBean implements StatefulJob, InterruptableJob{
    protected Logger log = LoggerFactory.getLogger(this.getClass());


    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
          log.debug("I begin update Action");
    }

}
