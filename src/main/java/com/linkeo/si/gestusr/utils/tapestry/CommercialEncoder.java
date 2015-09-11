package com.linkeo.si.gestusr.utils.tapestry;

/**
 * Created by wfarhat on 08/06/2015.
 */

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import org.apache.tapestry5.ValueEncoder;

public class CommercialEncoder implements ValueEncoder<Commercial> {

    private CommercialDao commercialDao;

    public CommercialEncoder(CommercialDao commercialDao) {
        this.commercialDao = commercialDao;
    }

    @Override
    public String toClient(Commercial value) {
        return String.valueOf(value.getIdCommercial());
    }

    @Override
    public Commercial toValue(String id) {
        return commercialDao.findById(Integer.parseInt(id));
    }

}