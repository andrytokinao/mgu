package com.linkeo.si.gestusr.pages.UserGroupJob;

import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SetupRender;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

public class UpdateJob {
    @Property
    private Integer idJob;

    @InjectPage
    CrudJob crudJob;

    @InjectComponent
    private Form form;

    @Property
    private Job job;

    @Inject
    JobService jobService;

    @Inject
    private Logger logger;

    @Inject
    private JobsDao jobsDao;

    void onActivate(Integer idJob) {
        this.idJob = idJob;
        job = jobService.findById(Long.valueOf(idJob));
        if (job != null) {
            crudJob.init(job.getIdUserGroupe());
        }
    }

    Integer onPassivate() {
        return idJob;
    }

    void onValidateFromForm() {
        if (StringUtils.isBlank(job.getLabelJob())) {
            form.recordError("The job label cannot be empty");
        }
        if (StringUtils.isBlank(job.getJobName())) {
            form.recordError("The job name cannot be empty");
        }
        if (StringUtils.isBlank(job.getIntituleJobLdap()) || !Utils.jobExistInLDAP(jobsDao, job.getIntituleJobLdap())) {
            form.recordError("The main job is empty or not found in LDAP " + job.getIntituleJobLdap());
        }
        if (!StringUtils.isBlank(job.getJobMemberLdap())) {
            String[] jobList = job.getJobMemberLdap().split(",");
            for (String jb : jobList) {
                if (!Utils.jobExistInLDAP(jobsDao, jb)) {
                    form.recordError("The job cannot be found in LDAP " + jb);
                }
            }
        }
        if (form.getHasErrors()) {
            return;
        }
        try {
            jobService.update(job);
            logger.info("Job #" + job.getLabelJob() + "updated successfully in database");

        } catch (Exception e) {
            form.recordError("Unable to update job: " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    void onPrepareForSubmit() {
        job = jobService.findById(Long.valueOf(idJob));
    }

    Object onCanceled() {
        return crudJob;
    }

    Object onSuccess() {
        return crudJob;
    }
}
