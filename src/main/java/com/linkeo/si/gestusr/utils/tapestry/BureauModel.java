package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.commons.collections.ListUtils;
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

public class BureauModel extends AbstractSelectModel {
    private List<Bureau> bureaux;

    public BureauModel(List<Bureau> bureaux) {
        this.bureaux = (bureaux != null ? bureaux : ListUtils.EMPTY_LIST);
	    Collections.sort(this.bureaux, new BeanComparator("zone"));
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
	    List<OptionGroupModel> groups = new ArrayList<>();

	    OptionGroupModel groupModel = null;
	    List<OptionModel> options = null;
	    Integer previousZone = null;
	    for (Bureau bureau : bureaux) {
	    	if (groupModel == null || previousZone == null || !previousZone.equals((bureau.getZone() == null ? -1 : bureau.getZone()))) {
			    options = new ArrayList<>();
	    		groupModel = new OptionGroupModelImpl("", false, options, MapUtils.EMPTY_MAP);
			    groups.add(groupModel);
			    previousZone = (bureau.getZone() == null ? -1 : bureau.getZone());
		    }
		    options.add(new OptionModelImpl(bureau.getNomBureau(), bureau));
	    }

	    return groups;
    }

    @Override
    public List<OptionModel> getOptions() {
        return null;
    }

}
