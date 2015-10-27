package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by tvillard on 10/09/2015.
 */

public class CommercialModel extends AbstractSelectModel {
    private List<Commercial> commerciaux;

    private CrmUtilisateurDao crmUtilisateurDao;

    private ZoneDao zoneDao;

    public CommercialModel(List<Commercial> commerciaux, CrmUtilisateurDao crmUtilisateurDao, ZoneDao zoneDao) {
        this.commerciaux = commerciaux;
        this.crmUtilisateurDao = crmUtilisateurDao;
        this.zoneDao = zoneDao;
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> options = new ArrayList<OptionModel>();
        if(commerciaux !=null) {
            for (Commercial commercial : commerciaux) {
                List<CrmUtilisateur> users = crmUtilisateurDao.findByProperty("uidUtilisateur", commercial.getUidCommercial());
                if (!users.isEmpty()) {
                    Zone zone = zoneDao.findById(commercial.getZone());
                    options.add(new OptionModelImpl(users.get(0).getPseudoUtilisateur() + " (" + zone.getNomZone() + ")", commercial));
                }
            }
        }
        return options;
    }

}
