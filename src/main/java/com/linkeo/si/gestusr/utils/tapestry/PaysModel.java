package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.entities.Pays;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.List;

public class PaysModel extends AbstractSelectModel {
    private List<Pays> paysList;

    public PaysModel(List<Pays> pays) {
        this.paysList = pays;
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> options = new ArrayList<>();
        for (Pays pays : paysList) {
            options.add(new OptionModelImpl(pays.getCodeAlpha2(), pays.getCodeAlpha2()));
        }
        return options;
    }

}
