package com.linkeo.si.gestusr.utils.tapestry;

/**
 * Created by wfarhat on 08/06/2015.
 */

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.JobService;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.services.ValueEncoderFactory;

public class JobsEncoder implements ValueEncoder<Job>, ValueEncoderFactory<Job> {

    private JobService jobService;

    public JobsEncoder(JobService jobService) {
        this.jobService = jobService;
    }

    @Override
    public String toClient(Job value) {
        return String.valueOf(value.getIdJob());
    }

    @Override
    public Job toValue(String id) {
        Job job = null;
        if (!id.isEmpty()) {
            try {
                job = jobService.findById(Long.valueOf(id));
            } catch (Exception ignored) {
            }
        }
        return job;
    }

    @Override
    public ValueEncoder<Job> create(Class<Job> type) {
        return this;
    }
}
