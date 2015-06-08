package com.linkeo.si.gestusr.utils.tapestry;

import java.util.ArrayList;
import java.util.List;

import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

/**
 * Created by wfarhat on 08/06/2015.
 */

public class ZoneModel extends AbstractSelectModel {
    private List<Zone> zones;

    public ZoneModel(List<Zone> zones) {
        this.zones = zones;
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> options = new ArrayList<OptionModel>();
        for (Zone zone : zones) {
            options.add(new OptionModelImpl(zone.getNomZone(), zone));
        }
        return options;
    }

}
