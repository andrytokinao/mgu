package com.linkeo.si.gestusr.actions;

import com.google.gson.Gson;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class SiapCommercialCreation extends AbstractAction implements  CreateUserAction{
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    public static final String[] params={GestusrConstants.declarationDataBeanfirstName,GestusrConstants.declarationDataBeanLastNme} ;

    @Autowired
    private CommercialDao commercialDao;

    public CommercialDao getCommercialDao() {
        return commercialDao;
    }

    public void setCommercialDao(CommercialDao commercialDao) {
        this.commercialDao = commercialDao;
    }

    @Override
    public void init(int idDeclaration, String jsonParameters) {
        this.idDeclaration=idDeclaration;
        this.donneesAction=jsonParameters;
    }

       @Override
    public void execute(  ){
        log.info("execution of action addCommercial  "+commercialDao.findById(4).getUidCommercial());
       /* Commercial commercial =new Commercial();
        commercial.setUidCommercial("testttt2");
        commercial.setCdz(4);
        commercial.setPriorite(2);
        commercial.setZone(5);
        commercial.setIdCommercial(0);
      //commercialDao.add(commercial);
      */


    }


}
