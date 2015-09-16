package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Criteria;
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
    public void addDeclaration(Declaration d) {
        session.save(d);
    }

    @Override
    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state) {
        return getDeclarations(type, state, null, null);
    }

    @Override
    public List<Declaration> getDeclarationsOfLastMonth(TypeDeclaration type, DeclarationState state) {
        return getDeclarations(type, state, null, getDateBeforOneMonth());
    }

    @Override
    public List<Declaration> getDeclarationsOfLastMonth(TypeDeclaration type, DeclarationState state, String userID) {
        return getDeclarations(type, state, userID, getDateBeforOneMonth());
    }

    @Override
    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state, String userID, Date date) {

        Criteria criteria = session.createCriteria(Declaration.class);
        criteria.add(Restrictions.eq(GestusrConstants.declarationState, state.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, type.toString()));
        if (userID != null) {
            criteria = criteria
                    .add(Restrictions.eq(GestusrConstants.declarationUidCreateur, userID));
        }
        if (date != null) {
            criteria = criteria
                    .add(Restrictions.ge(GestusrConstants.declarationDateTraitement, date));
        }
        List<Declaration> list = criteria.list();
        return list;
    }

    private Date getDateBeforOneMonth() {
        Calendar d1 = Calendar.getInstance();
        d1.add(Calendar.MONTH, -1);
        return d1.getTime();
    }

    @Override
    public Declaration findDeclarationByIdCreate(Long id) {
        return (Declaration) session.createCriteria(Declaration.class).add(Restrictions.idEq(id)).uniqueResult();
    }

    @Override
    public Declaration findDeclarationByUid(String uid) {
        return (Declaration) session
                .createCriteria(Declaration.class)
                .add(Restrictions.eq("uidUser", uid)).uniqueResult();
    }
}
