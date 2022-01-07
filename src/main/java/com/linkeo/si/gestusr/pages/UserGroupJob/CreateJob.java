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
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;


public class CreateJob {
    @Property
    private Integer idUserGroup;

    @Inject
    private Logger logger;

    @InjectComponent
    private Form form;

    @InjectPage
    CrudJob crudJob;

    @Inject
    JobService jobService;

    @Property
    private Job job;

    @Inject
    private JobsDao jobsDao;

    void onActivate(Integer idUserGroup) {
        if (job == null) {
            job = new Job();
        }
        this.idUserGroup = idUserGroup;
        job.setIdUserGroupe(idUserGroup);
        crudJob.init(idUserGroup);
    }

    Integer onPassivate() {
        return idUserGroup;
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
            jobService.save(job);
            logger.info("Job #" + job.getLabelJob() + " saved successfully in database");

        } catch (Exception e) {
            form.recordError("Unable to create job: " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    Object onCanceled() {
        return crudJob;
    }

    Object onSuccess() {
        return crudJob;
    }

    void onPrepareForRender() throws Exception {
        if (form.isValid()) {
            job = new Job();
        }
    }
}
