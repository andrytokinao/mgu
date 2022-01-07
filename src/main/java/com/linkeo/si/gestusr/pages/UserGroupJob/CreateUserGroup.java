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
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SetupRender;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class CreateUserGroup {
    @Inject
    private Logger logger;

    @InjectComponent
    private Form form;

    @InjectPage
    CrudUserGroup crudUserGroup;

    @Inject
    UserGroupService userGroupService;

    @Property
    private UserGroup userGroup;

    @Inject
    private PaysDao paysDao;

    private List<Pays> pays;

    @Inject
    private Messages messages;

    @Transactional
    @SetupRender
    void setupRender() {
        this.pays = paysDao.findAll();
        if (CollectionUtils.isEmpty(pays)) {
            this.pays = ListUtils.EMPTY_LIST;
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
            userGroupService.save(userGroup);
            logger.info("userGroup #" + userGroup.getNom() + "saved successfully in database");
        } catch (Exception e) {
            form.recordError("Unable to create a new userGroup: " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    Object onCanceled() {
        return crudUserGroup;
    }

    Object onSuccess() {
        return crudUserGroup;
    }

    void onPrepareForRender() throws Exception {
        if (form.isValid()) {
            userGroup = new UserGroup();
        }
    }

    public SelectModel getPaysModel() {
        return (new PaysModel(pays));
    }

    public PaysEncoder getPaysEncoder() {
        return new PaysEncoder();
    }

}
