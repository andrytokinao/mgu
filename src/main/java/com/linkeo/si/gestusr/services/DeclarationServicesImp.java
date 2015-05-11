package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.entities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationState;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */
public class DeclarationServicesImp implements  DeclarationServices {

    @Inject
    private Session session;

    @Override
    public void updateDeclaration(Declaration d) {
        session.persist(d);
    }

    @Override
    public void addDeclaration(Declaration d) {
        session.save(d);
    }

    @Override
    public List<Declaration> getTraitedDeclarationsOfLastMonth() {
        /*
         * on calcule le date avant un mois
         */
        Date dmoins=getDateBeforOneMonth();
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq("state", DeclarationState.TRAITEE.toString()))
                .add(Restrictions.between("dateTraitement",new Date(), dmoins))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getStandByDeclarations() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq("state", DeclarationState.STANDBY.toString()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getInProgressDeclarations() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq("state", DeclarationState.EN_COURS.toString()))
                .list();
        return declarations;
    }

    private Date getDateBeforOneMonth(){
        Calendar d1 = Calendar.getInstance();
        d1.add(Calendar.MONTH, -1);
        return d1.getTime() ;
    }
}
