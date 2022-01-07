package com.linkeo.si.gestusr.pages.UserGroupJob;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.services.UserGroupService;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;

import java.util.Collections;
import java.util.List;

public class CrudUserGroup {
    @Inject
    private UserGroupService userGroupService;

    @Property
    private List<UserGroup> userGroups;

    @Property
    private UserGroup userGroup;

    @Inject
    private BeanModelSource beanModelSource;

    @Inject
    private Messages messages;

    void setupRender() {
        userGroups = userGroupService.findAll();
        Collections.sort(userGroups, new BeanComparator("nom"));
    }

    public BeanModel<UserGroup> getUserGroupModel() {
        BeanModel<UserGroup> gridDataBranForUserGroup = beanModelSource.createDisplayModel(UserGroup.class, messages);
        gridDataBranForUserGroup.add("action", null);
        gridDataBranForUserGroup.include("nom", "pays", "organisationIds", "actif", "action");
        return gridDataBranForUserGroup;
    }
}
