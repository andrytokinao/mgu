package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.entities.Departement;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionGroupModelImpl;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.List;

public class DepartementModel extends AbstractSelectModel {
    private List<Departement> departements;

    public DepartementModel(List<Departement> departements) {
        this.departements = (departements != null ? departements : ListUtils.EMPTY_LIST);
        ;
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        List<OptionGroupModel> groups = new ArrayList<>();
        OptionGroupModel groupModel = null;
        List<OptionModel> options = null;
        Integer previousZone = null;

        for (Departement departement : departements) {
            if (groupModel == null || previousZone == null || !previousZone.equals((departement.getIdZone() == null ? -1 : departement.getIdZone()))) {
                options = new ArrayList<>();
                groupModel = new OptionGroupModelImpl("", false, options, MapUtils.EMPTY_MAP);
                groups.add(groupModel);
                previousZone = (departement.getIdZone() == null ? -1 : departement.getIdZone());
            }
            options.add(new OptionModelImpl(departement.getNomDepartement(), departement));
        }
        return groups;
    }

    @Override
    public List<OptionModel> getOptions() {
        return null;
    }
}
