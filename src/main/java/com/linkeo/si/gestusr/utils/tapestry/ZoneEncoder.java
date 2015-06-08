package com.linkeo.si.gestusr.utils.tapestry;

/**
 * Created by wfarhat on 08/06/2015.
 */

import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.tapestry5.ValueEncoder;

public class ZoneEncoder implements ValueEncoder<Zone> {

    private ZoneDao zoneDao;

    public ZoneEncoder(ZoneDao zoneDao) {
        this.zoneDao = zoneDao;
    }

    @Override
    public String toClient(Zone value) {
        return String.valueOf(value.getIdZone());
    }

    @Override
    public Zone toValue(String id) {
        return zoneDao.findById(Integer.parseInt(id));
    }

}