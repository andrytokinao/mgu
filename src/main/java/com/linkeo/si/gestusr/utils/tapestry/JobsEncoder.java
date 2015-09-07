package com.linkeo.si.gestusr.utils.tapestry;

/**
 * Created by wfarhat on 08/06/2015.
 */

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.tapestry5.ValueEncoder;

public class JobsEncoder implements ValueEncoder<Jobs> {

    private JobsDao jobsDao;

    public JobsEncoder(JobsDao jobsDao) {
        this.jobsDao = jobsDao;
    }

    @Override
    public String toClient(Jobs value) {
        return String.valueOf(value.getCn());
    }

    @Override
    public Jobs toValue(String id) {
        return jobsDao.findByPrimaryKey(id);
    }

}