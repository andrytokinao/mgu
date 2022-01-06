package com.linkeo.si.gestusr.pages.UserGroupJob;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.UserGroupService;
import org.apache.commons.collections.ListUtils;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SetupRender;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class CrudJob {
    @Property
    private Integer idUserGroup;

    @Inject
    JobService jobService;

    @Inject
    UserGroupService userGroupService;

    @Property
    private List<Job> jobList;

    @Property
    private Job job;

    @Inject
    private Messages messages;

    @Inject
    private BeanModelSource beanModelSource;

    void onActivate(Integer idUserGroup) {
        init(idUserGroup);
    }

    void init(Integer idUserGroup) {
        this.idUserGroup = idUserGroup;
    }

    Integer onPassivate() {
        return idUserGroup;
    }

    @Transactional
    @SetupRender
    void setupRender() {
        UserGroup userGroup = userGroupService.findById(idUserGroup);
        if (userGroup != null) {
            jobList = jobService.findJobByUserGroup(userGroup);
        } else {
            jobList = ListUtils.EMPTY_LIST;
        }
    }

    public BeanModel<Job> getJobListModel() {
        BeanModel<Job> gridDataBranForUserGroup = beanModelSource.createDisplayModel(Job.class, messages);
        gridDataBranForUserGroup.add("action", null);
        gridDataBranForUserGroup.include("labelJob", "jobName", "isCommercialUser", "isJiraUser", "isCrmUser", "jobActif", "action");
        return gridDataBranForUserGroup;
    }
}
