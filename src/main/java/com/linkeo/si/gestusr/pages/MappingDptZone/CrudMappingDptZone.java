package com.linkeo.si.gestusr.pages.MappingDptZone;

import com.linkeo.si.gestusr.hibernate.apc.dao.CrmMappingDptZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmMappingDptZone;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.commons.collections.ComparatorUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class CrudMappingDptZone {
    @Inject
    private Logger logger;

    @Property
    private List<CrmMappingDptZone> mappingList;

    @Property
    private CrmMappingDptZone mapping;

    @Inject
    private CrmMappingDptZoneDao crmMappingDptZoneDao;

    @Property
    @Persist(PersistenceConstants.FLASH)
    private String errorMessage;

    @Property
    @Persist(PersistenceConstants.FLASH)
    private String infoMessage;

    @Inject
    private Messages messages;

    void setupRender() {
        mappingList = crmMappingDptZoneDao.findAll();
        Collections.sort(mappingList, new BeanComparator("codeDepartement"));
    }

    void onDelete(Integer id) {
        errorMessage = null;
        infoMessage = null;
        try {
            crmMappingDptZoneDao.delete(id);
            infoMessage = "Successfully deleted row with id " + id;
        } catch (Exception e) {
            errorMessage = "Unable to delete this row. Database said: " + ExceptionUtils.getRootCauseMessage(e);
        }
    }
}
