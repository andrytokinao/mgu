package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.commons.collections.MapUtils;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionGroupModelImpl;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by wfarhat on 08/06/2015.
 */

public class ZoneModel extends AbstractSelectModel {
    private List<Zone> zones;

    public ZoneModel(List<Zone> zones) {
        this.zones = zones;
	    Collections.sort(zones, new BeanComparator("orgznisationId"));
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
	    List<OptionGroupModel> groups = new ArrayList<>();

	    OptionGroupModel groupModel = null;
	    List<OptionModel> options = null;
	    Integer previousOrganisation = null;
	    for (Zone zone : zones) {
	    	if (groupModel == null || previousOrganisation == null || !previousOrganisation.equals((zone.getOrgznisationId() == null ? -1 : zone.getOrgznisationId()))) {
			    options = new ArrayList<>();
	    		groupModel = new OptionGroupModelImpl("", false, options, MapUtils.EMPTY_MAP);
			    groups.add(groupModel);
			    previousOrganisation = (zone.getOrgznisationId() == null ? -1 : zone.getOrgznisationId());
		    }
		    options.add(new OptionModelImpl(zone.getNomZone(), zone));
	    }

	    return groups;
    }

    @Override
    public List<OptionModel> getOptions() {
        return null;
    }

}
