package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.utils.JobsList;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by tvillard on 04/09/2015.
 */

public class JobsModel extends AbstractSelectModel {
    private List<JobsList> jobs;

    public JobsModel(List<JobsList> jobs) {
        this.jobs = jobs;
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> options = new ArrayList<OptionModel>();
        for (JobsList job : jobs) {
            options.add(new OptionModelImpl(job.getLabel(), job));
        }
        return options;
    }

}
