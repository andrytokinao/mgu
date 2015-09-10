package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */


public class DeclarationServiceImp implements DeclarationService {

//    @Inject
//    private HibernateSessionManager manager;

    @Inject
    private Session session;

    private boolean isInjectedSession = true;

    @Override
    public void updateDeclaration(Declaration d) {
        session.update(d);
        session.flush();
        //    manager.commit();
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
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.TRAITEE.toString()))
                .add(Restrictions.ge(GestusrConstants.declarationDateTraitement, getDateBeforOneMonth()))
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

    private Date getDateBeforOneMonth() {
        Calendar d1 = Calendar.getInstance();
        d1.add(Calendar.MONTH, -1);
        return d1.getTime();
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

    @Override
    public void clear() {
        SessionFactory sessionFactory = session.getSessionFactory();
        if (!isInjectedSession) {
            //Si session ouverte et qui n'est pas celle injectee, on la ferme
            session.close();
        } else {
            //Si session injectee, on ne la ferme pas car partagee avec d'autres services
            isInjectedSession = false;
        }
        //Pour corriger un probleme de session pas a jour, on en ouvre une autre
        session = sessionFactory.openSession();
    }

    @Override
    public List<Declaration> getInProgressDeclarationsCreate(String userID) {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationUidCreateur, userID))
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getTraitedDeclarationsCreateOfLastMonth(String userID) {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationUidCreateur, userID))
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.TRAITEE.toString()))
                .add(Restrictions.ge(GestusrConstants.declarationDateTraitement, getDateBeforOneMonth()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }

    @Override
    public List<Declaration> getReadyForValidationDeclarationsCreate(String userID) {
        List<Declaration> declarations = session.createCriteria(Declaration.class)
                .add(Restrictions.eq(GestusrConstants.declarationUidCreateur, userID))
                .add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.A_VALIDER.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .list();
        return declarations;
    }
}
