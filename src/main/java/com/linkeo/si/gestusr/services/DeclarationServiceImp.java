package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */



public class DeclarationServiceImp implements DeclarationService {


    @Inject
    private HibernateSessionManager manager;

    @Inject
    private Session session;

    @Override
    public void updateDeclaration(Declaration d) {
        session.update(d);
        manager.commit();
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

        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq("state", DeclarationState.TRAITEE.toString()))
                .add(Restrictions.ge(GestusrConstants.declarationDateTraitement, getDateBeforOneMonth()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getStandByDeclarations() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.STANDBY.toString()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getInProgressDeclarations() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .list();
        return declarations;
    }

    private Date getDateBeforOneMonth(){
        Calendar d1 = Calendar.getInstance();
        d1.add(Calendar.MONTH, -1);
        return d1.getTime() ;
    }

    @Override
    public List<Declaration> getReadyForValidationDeclarations() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.A_VALIDER.toString()))
                .list();
        return declarations;
    }

    @Override
    public Declaration findDeclarationById(Long id) {
        return (Declaration) session.createCriteria(Declaration.class).add(Restrictions.idEq(id)).uniqueResult();
    }
}
