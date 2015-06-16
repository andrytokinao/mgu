package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.pages.DeclarationDepart;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import org.apache.tapestry5.annotations.InjectPage;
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
    public List<Declaration> getTraitedDeclarationsCreateOfLastMonth() {
        /*
         * on calcule le date avant un mois
         */

        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq("state", DeclarationState.TRAITEE.toString()))
                .add(Restrictions.ge(GestusrConstants.declarationDateTraitement, getDateBeforOneMonth()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getStandByDeclarationsCreate() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.STANDBY.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getInProgressDeclarationsCreate() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }

    private Date getDateBeforOneMonth(){
        Calendar d1 = Calendar.getInstance();
        d1.add(Calendar.MONTH, -1);
        return d1.getTime() ;
    }

    @Override
    public List<Declaration> getReadyForValidationDeclarationsCreate() {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.A_VALIDER.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }

    @Override
    public Declaration findDeclarationByIdCreate(Long id) {
        return (Declaration) session.createCriteria(Declaration.class).add(Restrictions.idEq(id)).uniqueResult();
    }

    @Override
    public Declaration findDeclarationByUid(String uid) {
        return (Declaration) session.createCriteria(Declaration.class)
                .add(Restrictions.eq("uidUser", uid)).uniqueResult();

    }
}
