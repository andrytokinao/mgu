package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.entities.Departement;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.List;

public class DepartementModel extends AbstractSelectModel {
    private List<Departement> departements;

    public DepartementModel(List<Departement> departements) {
        this.departements = departements;
    }


    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> optionModels = new ArrayList<OptionModel>();
        for (Departement departement : departements) {
            optionModels.add(new DepartementOptionModel(departement));
        }
        return optionModels;
    }
}
