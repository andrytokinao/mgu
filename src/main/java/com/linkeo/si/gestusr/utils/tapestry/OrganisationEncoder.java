package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import org.apache.tapestry5.ValueEncoder;

public class OrganisationEncoder implements ValueEncoder<Organisation> {

    private OrganisationDao organisationDao;

    public OrganisationEncoder(OrganisationDao organisationDao) {
        this.organisationDao = organisationDao;
    }

    @Override
    public String toClient(Organisation value) {
        return String.valueOf(value.getIdOrganisation());
    }

    @Override
    public Organisation toValue(String id) {
        Organisation organisation = null;
        if (!id.isEmpty()) {
            try {
                organisation = organisationDao.findById(Integer.parseInt(id));
            } catch (Exception ignored) {
            }
        }
        return organisation;
    }

}