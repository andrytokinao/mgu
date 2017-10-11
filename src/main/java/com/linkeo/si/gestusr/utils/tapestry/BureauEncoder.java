package com.linkeo.si.gestusr.utils.tapestry;

/**
 * Created by wfarhat on 08/06/2015.
 */

import com.linkeo.si.gestusr.hibernate.apc.dao.BureauDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import org.apache.tapestry5.ValueEncoder;

public class BureauEncoder implements ValueEncoder<Bureau> {

    private BureauDao bureauDao;

    public BureauEncoder(BureauDao bureauDao) {
        this.bureauDao = bureauDao;
    }

    @Override
    public String toClient(Bureau value) {
        return String.valueOf(value.getIdBureau());
    }

    @Override
    public Bureau toValue(String id) {
        return bureauDao.findById(Integer.parseInt(id));
    }

}
