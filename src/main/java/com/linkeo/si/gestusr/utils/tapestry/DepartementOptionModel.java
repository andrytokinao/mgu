package com.linkeo.si.gestusr.utils.tapestry;


import com.linkeo.si.gestusr.hibernate.apc.entities.Departement;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.OptionModel;

import java.util.Map;

/**
 * @author frabaliharitovo
 */
public class DepartementOptionModel implements OptionModel
{
    private Departement departement;


    @Override
    public Map<String, String> getAttributes()
    {
        return null;
    }

    public DepartementOptionModel(Departement departement)
    {
        this.departement = departement;
    }

    @Override
    public String getLabel()
    {
        if (departement == null)
        {
            return StringUtils.EMPTY;
        }

        String returnVal = this.departement.getCodeDepartement() + " / " + this.departement.getNomDepartement();

        return returnVal;
    }

    @Override
    public Object getValue()
    {
        return this.departement;
    }

    @Override
    public boolean isDisabled()
    {
        return false;
    }

}
