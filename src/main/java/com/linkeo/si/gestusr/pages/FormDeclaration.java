package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 02/09/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.tapestry.JobsEncoder;
import com.linkeo.si.gestusr.utils.tapestry.JobsModel;
import com.linkeo.si.gestusr.utils.tapestry.ZoneEncoder;
import com.linkeo.si.gestusr.utils.tapestry.ZoneModel;
import org.apache.log4j.Logger;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.ioc.annotations.Inject;

import java.util.Date;
import java.util.List;

public class FormDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    private List<Zone> zones;

    @Inject
    private ZoneDao zoneDao;

    private Zone selectedZone;

    @Persist
    private DeclarationDataBean declarationDataBean;

    private Declaration declaration;

//    @Component(id = "firstNameFild")
//    private TextField firstNameFild;


    void setupRender() {
        if (declaration != null) {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            logger.debug("declaration Id  wanted: " + declaration.getId());
            logger.debug("declaration date: " + declaration.getDonnees());
            declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
        } else {
            declarationDataBean = new DeclarationDataBean();
        }

        zones = zoneDao.findAll();
    }

    public SelectModel getZoneModel() {
        return (new ZoneModel(zones));
    }

    public ZoneEncoder getZoneEncoder() {
        return new ZoneEncoder(zoneDao);
    }

    public DeclarationDataBean getDeclarationDataBean() {
        return declarationDataBean;
    }

    public boolean validateFields() {
        return false;
    }

    public Zone getSelectedZone() {
        return selectedZone;
    }

    public void setSelectedZone(Zone selectedZone) {
        this.selectedZone = selectedZone;
    }

    public void setDeclaration(Declaration declaration) {
        this.declaration = declaration;
    }
}

