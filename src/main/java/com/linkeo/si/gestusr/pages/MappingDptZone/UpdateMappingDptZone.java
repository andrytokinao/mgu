package com.linkeo.si.gestusr.pages.MappingDptZone;

import com.linkeo.si.gestusr.hibernate.apc.dao.BureauDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmMappingDptZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmMappingDptZone;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.utils.tapestry.*;
import org.apache.commons.httpclient.util.ExceptionUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.BeanEditForm;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.springframework.security.userdetails.ldap.Person;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class UpdateMappingDptZone {
    private final static Integer ORGANISATION_ID_FRANCE = 14;
    private final static Integer ORGANISATION_ID_TELEVENTE = 12;

    @Property
    private Integer idMapping;

    @Inject
    private Logger logger;

    @Property
    private CrmMappingDptZone mapping;

    @InjectPage
    private CrudMappingDptZone crudMappingDptZonePage;

    @InjectComponent
    private Form form;

    @Inject
    private CrmMappingDptZoneDao crmMappingDptZoneDao;

    @Inject
    private ZoneDao zoneDao;

    @Inject
    private BureauDao bureauDao;

    @Inject
    private CommercialDao commercialDao;

    @Property
    @Persist(PersistenceConstants.FLASH)
    private String errorMessage;

    private List<Zone> zones;
    private List<Bureau> bureaux;
    private List<Commercial> commercialList;
    private List<Commercial> technicoList;

    @Inject
    private Messages messages;

    public SelectModel getZoneModel() {
        return (new ZoneModel(zones));
    }
    public ZoneEncoder getZoneEncoder() {
        return new ZoneEncoder(zoneDao);
    }

    public SelectModel getBureauModel() {
        return (new BureauModel(bureaux));
    }
    public BureauEncoder getBureauEncoder() {
        return new BureauEncoder(bureauDao);
    }

    public SelectModel getCommercialModel() {
        return (new UidCommercialModel(commercialList, zoneDao));
    }
    public SelectModel getTechnicoModel() {
        return (new UidCommercialModel(technicoList, zoneDao));
    }
    public CommercialEncoder getCommercialEncoder() {
        return new CommercialEncoder(commercialDao);
    }

    void onActivate(Integer idMapping) {
        this.idMapping = idMapping;
    }

    Integer onPassivate() {
        return idMapping;
    }

    @Transactional
    @SetupRender
    void setupRender() {
        String query = zoneDao.queryForFindAll("orgznisationId in (" + ORGANISATION_ID_FRANCE + ", " + ORGANISATION_ID_TELEVENTE + ") ");
        this.zones = zoneDao.getHibernateTemplate().find(query);

        this.bureaux = bureauDao.findAll();

        List<Commercial> drOrRbList = commercialDao.find(commercialDao.queryForFindAll("(commercialRole in (7, 3, 2) AND dateDepart IS NULL) "), null);

        this.commercialList = commercialDao.find(commercialDao.queryForFindAll("(commercialProfil = 4 AND commercialRole = 1 AND dateDepart IS NULL) "), null);
        this.commercialList.addAll(drOrRbList);

        this.technicoList = commercialDao.find(commercialDao.queryForFindAll("(commercialProfil = 5 AND commercialRole = 1 AND dateDepart IS NULL) "), null);
        this.technicoList.addAll(drOrRbList);

        // We're doing this here instead of in onPrepareForRender() because mapping is used outside the form...

        // If fresh start, make sure there's an object available.
        if (form.isValid()) {
            mapping = crmMappingDptZoneDao.findById(idMapping);
            // Handle null object in the template.
        }
    }

    void onPrepareForSubmit() {
        // Get object for the form fields to overlay.
        mapping = crmMappingDptZoneDao.findById(idMapping);
        if (mapping == null) {
            form.recordError("CrmMappingDptZone object with id " + idMapping + " has been deleted by another process.");
            // Instantiate an empty person to avoid NPE in the BeanEditForm.
            mapping = new CrmMappingDptZone();
        }
    }

    Object onCanceled() {
        return crmMappingDptZoneDao;
    }

    void onValidateFromForm() {
        if (StringUtils.isBlank(mapping.getCodeDepartement())) {
            form.recordError("Le code département est obligatoire");
        }

        if (mapping.getZone() == null) {
            form.recordError("La zone est obligatoire");
        } else {
            if (mapping.getBureau() != null && mapping.getBureau().getZone() != null && !mapping.getBureau().getZone().equals(mapping.getZone().getIdZone())) {
                form.recordError("Le bureau " + mapping.getBureau().getNomBureau() + " ne fait pas partie de la région " + mapping.getZone().getNomZone());
            }

            if (mapping.getCommercial() != null && mapping.getCommercial().getZone() != null && !mapping.getCommercial().getZone().equals(mapping.getZone().getIdZone())) {
                form.recordError("Le commercial " + mapping.getCommercial().getUidCommercial() + " ne fait pas partie de la région " + mapping.getZone().getNomZone());
            }

            if (mapping.getTechnico() != null && mapping.getTechnico().getZone() != null && !mapping.getTechnico().getZone().equals(mapping.getZone().getIdZone())) {
                form.recordError("Le technico " + mapping.getTechnico().getUidCommercial() + " ne fait pas partie de la région " + mapping.getZone().getNomZone());
            }
        }

        if (form.getHasErrors()) {
            return;
        }

        try {
            crmMappingDptZoneDao.update(mapping);
            logger.debug(mapping + " updated in database");
        } catch (Exception e) {
            form.recordError("Unable to update mapping. Database said: " + ExceptionUtils.getRootCauseMessage(e));
        }
    }

    Object onSuccess() {
        return crudMappingDptZonePage;
    }
}
