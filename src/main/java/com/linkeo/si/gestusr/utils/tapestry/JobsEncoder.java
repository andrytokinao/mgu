package com.linkeo.si.gestusr.utils.tapestry;

/**
 * Created by wfarhat on 08/06/2015.
 */

import com.linkeo.si.gestusr.utils.JobsList;
import org.apache.tapestry5.ValueEncoder;

public class JobsEncoder implements ValueEncoder<JobsList> {

    @Override
    public String toClient(JobsList value) {
        return String.valueOf(value.getLabel());
    }

    @Override
    public JobsList toValue(String id) {
        return JobsList.getJobByLabel(id);
    }
}
