package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.commons.collections.ComparatorUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionGroupModelImpl;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UidCommercialModel extends AbstractSelectModel {
    private List<Commercial> commerciaux;
    private ZoneDao zoneDao;

    public UidCommercialModel(List<Commercial> commerciaux, ZoneDao zoneDao) {
        this.commerciaux = commerciaux;
        this.zoneDao = zoneDao;

        Collections.sort(commerciaux, ComparatorUtils.chainedComparator(new BeanComparator("zone"), new BeanComparator("uidCommercial")));
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        List<OptionGroupModel> groups = new ArrayList<>();

        OptionGroupModel groupModel = null;
        List<OptionModel> options = null;
        Integer previousZone = null;
        for (Commercial commercial : commerciaux) {
            if (groupModel == null || previousZone == null || !previousZone.equals((commercial.getZone() == null ? -1 : commercial.getZone()))) {
                options = new ArrayList<>();
                Zone zone = zoneDao.findById(commercial.getZone());
                groupModel = new OptionGroupModelImpl(zone.getNomZone(), false, options, MapUtils.EMPTY_MAP);
                groups.add(groupModel);
                previousZone = (commercial.getZone() == null ? -1 : commercial.getZone());
            }
            String role = "";
            if (commercial.getCommercialRole() != null) {
                switch (commercial.getCommercialRole()) {
                    case 7:
                        role = " (RBA)"; break;
                    case 3:
                        role = " (RB)"; break;
                    case 2:
                        role = " (DR)"; break;
                }
            }
            options.add(new OptionModelImpl(commercial.getUidCommercial() + role, commercial));
        }

        return groups;
    }

    @Override
    public List<OptionModel> getOptions() {
        return null;
    }

}
