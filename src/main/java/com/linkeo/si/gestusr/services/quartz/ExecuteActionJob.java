package com.linkeo.si.gestusr.services.quartz;
import com.linkeo.si.gestusr.actions.SiapCommercialCreation;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Repository;


@Repository
public class ExecuteActionJob extends QuartzJobBean implements  InterruptableJob,ExecuteActionJobInterface {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ApplicationContext appContext;

    private SiapCommercialCreation siapCommercialCreation;

    @Override
	public void interrupt() throws UnableToInterruptJobException {
	}

	@Override
      protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        SiapCommercialCreation siapCommercialCreation=new SiapCommercialCreation();
        try {
            siapCommercialCreation = GestusrContext.getApplicationContext(context).getBean(SiapCommercialCreation.class);

            /*
             * chercher les
             */
        } catch (Exception e) {
            e.printStackTrace();
        }
        siapCommercialCreation.execute();
    }


}
