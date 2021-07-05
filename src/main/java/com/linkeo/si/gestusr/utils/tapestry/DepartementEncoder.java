package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.dao.DepartementDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Departement;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ValueEncoder;

public class DepartementEncoder implements ValueEncoder<Departement> {

    private DepartementDao departementDao;

    public DepartementEncoder(DepartementDao departementDao) {
        this.departementDao = departementDao;
    }

    @Override
    public String toClient(Departement value) {
        if (value == null) {
            return StringUtils.EMPTY;
        }
        return String.valueOf(value.getIdDepartement());
    }

    @Override
    public Departement toValue(String id) {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        return departementDao.findById(Integer.parseInt(id));
    }

}
