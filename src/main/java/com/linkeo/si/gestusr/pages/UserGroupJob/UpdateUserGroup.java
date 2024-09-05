package com.linkeo.si.gestusr.pages.UserGroupJob;

import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Pays;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.services.UserGroupService;
import com.linkeo.si.gestusr.utils.tapestry.PaysEncoder;
import com.linkeo.si.gestusr.utils.tapestry.PaysModel;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class UpdateUserGroup {
    @Property
    private Integer idUserGroup;

    @InjectPage
    CrudUserGroup crudUserGroup;

    @InjectComponent
    private Form form;

    @Property
    private UserGroup userGroup;

    @Inject
    private PaysDao paysDao;

    private List<Pays> pays;

    @Inject
    UserGroupService userGroupService;

    @Inject
    private Messages messages;

    @Inject
    private Logger logger;

    void onActivate(Integer idUserGroup) {
        this.idUserGroup = idUserGroup;
    }

    Integer onPassivate() {
        return idUserGroup;
    }

    @Transactional
    @SetupRender
    public void setupRender() {
        this.pays = paysDao.findAll();
        if (CollectionUtils.isEmpty(pays)) {
            this.pays = ListUtils.EMPTY_LIST;
        }
        if (form.isValid()) {
            userGroup = userGroupService.findById(idUserGroup);
        }
    }

    void onValidateFromForm() {
        if (StringUtils.isBlank(userGroup.getNom())) {
            form.recordError(messages.get("error_usergroup_name"));
        }
        if (form.getHasErrors()) {
            return;
        }
        try {
            userGroupService.update(userGroup);
            logger.info("userGroup #" + userGroup.getNom() + "updated successfully in database");
        } catch (Exception e) {
            form.recordError("Unable to update userGroup: " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    void onPrepareForSubmit() {
        userGroup = userGroupService.findById(idUserGroup);
    }

    Object onCanceled() {
        return crudUserGroup;
    }

    Object onSuccess() {
        return crudUserGroup;
    }

    public SelectModel getPaysModel() {
        return (new PaysModel(pays));
    }

    public PaysEncoder getPaysEncoder() {
        return new PaysEncoder();
    }
}
