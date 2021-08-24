package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrganisationModel extends AbstractSelectModel {
    private List<Organisation> organisations;

    public OrganisationModel(List<Organisation> organisations) {
        this.organisations = organisations;
        Collections.sort(organisations, new BeanComparator("nomOrganisation"));
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> options = new ArrayList<>();
        for (Organisation organisation : organisations) {
            options.add(new OptionModelImpl(organisation.getNomOrganisation(), organisation));
        }
        return options;
    }

}
