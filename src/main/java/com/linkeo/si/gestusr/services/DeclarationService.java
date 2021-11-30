package com.linkeo.si.gestusr.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.*;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */
@Repository
public class DeclarationService extends GenericDAO<Declaration> {

    @Autowired
    public DeclarationService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    public Declaration findDeclarationByIdCreate(Long id) {
        return (Declaration) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration", id);
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Declaration.class);
    }

    public Declaration findById(Long id) {
        return (Declaration) getSession().createCriteria(Declaration.class)
                .add(Restrictions.idEq(id))
                .uniqueResult();
    }

    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state, boolean declarationSendingAccess) {
        return getDeclarations(type, state, null, null, declarationSendingAccess);
    }

    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state) {
        return getDeclarations(type, state, null, null);
    }

    public List<Declaration> getDeclarationsOfLastMonth(TypeDeclaration type, DeclarationState state) {
        return getDeclarations(type, state, null, getDateBeforOneMonth());
    }

    public List<Declaration> getDeclarationsOfLastMonth(TypeDeclaration type, DeclarationState state, String userID) {
        return getDeclarations(type, state, userID, getDateBeforOneMonth());
    }

    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state, String userID, Date date) {
        return getDeclarations(type, state, userID, date, false);
    }

    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state, String userID, Date date, boolean declarationSendingAccess) {
        Session session = getSession();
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

        if (!declarationSendingAccess) {
            criteria = criteria.add(Restrictions.not(Restrictions.eq(GestusrConstants.declarationId, Utils.ID_DECLARATION_SENDING_ACCESS)));
        }

        criteria.addOrder(Order.desc(GestusrConstants.declarationDateCreation));
        return (List<Declaration>) criteria.list();
    }

    public List<Declaration> getDeclarationsDepartOfLastMonth() {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        criteria.add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.TRAITEE.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.UPDATE.toString()));
        //Si ticket Jira, alors c'est une déclaration de départ
        criteria = criteria
                .add(Restrictions.isNotNull("jiraTicket"));
        Date currentDate = new Date();
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(currentDate);
        cal1.add(Calendar.MONTH, -1);
        Date dateBefore = cal1.getTime();
        criteria = criteria
                .add(Restrictions.between(GestusrConstants.declarationDateTraitement, dateBefore, currentDate));
        criteria.addOrder(Order.desc(GestusrConstants.declarationDateTraitement));
        return (List<Declaration>) criteria.list();
    }

    private Date getDateBeforOneMonth() {
        Calendar d1 = Calendar.getInstance();
        d1.add(Calendar.MONTH, -1);
        return d1.getTime();
    }

    public Declaration getDeclarationByMail(String mail) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        Declaration declaration = (Declaration) criteria.add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .add(Restrictions.like(GestusrConstants.declarationDonnees, "%\"" + GestusrConstants.declarationDataBeanLinkeoMail + "\":\"" + mail + "\"%"))
                .setMaxResults(1).uniqueResult();
        return declaration;
    }

    public Declaration getUser(String firstName, String lastName) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        Declaration declaration = (Declaration) criteria.add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .add(Restrictions.like(GestusrConstants.declarationDonnees, "%\"" + GestusrConstants.declarationDataBeanfirstName + "\":\"" + firstName + "\"%"))
                .add(Restrictions.like(GestusrConstants.declarationDonnees, "%\"" + GestusrConstants.declarationDataBeanLastName + "\":\"" + lastName + "\"%"))
                .setMaxResults(1).uniqueResult();
        return declaration;
    }

    public Declaration getDeclarationByLogin(String login) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        Declaration declaration = (Declaration) criteria.add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationType, TypeDeclaration.CREATE.toString()))
                .add(Restrictions.like(GestusrConstants.declarationDonnees, "%\"" + GestusrConstants.declarationDataBeanLogin + "\":\"" + login + "\"%"))
                .setMaxResults(1).uniqueResult();
        return declaration;
    }

    public Declaration getDeclarationByUID(String uid) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        Declaration declaration = (Declaration) criteria
                .add(Restrictions.eq(GestusrConstants.declarationUidUser, uid))
                .addOrder(Order.desc(GestusrConstants.declarationDateTraitement))
                .setMaxResults(1).uniqueResult();
        return declaration;
    }

    public Declaration getDeclarationByUIDEnCours(String uid) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        Declaration declaration = (Declaration) criteria.add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.EN_COURS.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationUidUser, uid))
                .setMaxResults(1).uniqueResult();
        return declaration;
    }

    public Declaration getDeclarationByUIDAndTreated(String uid) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(Declaration.class);
        Declaration declaration = (Declaration) criteria.add(Restrictions.eq(GestusrConstants.declarationState, DeclarationState.TRAITEE.toString()))
                .add(Restrictions.eq(GestusrConstants.declarationUidUser, uid))
                .setMaxResults(1).uniqueResult();
        return declaration;
    }

    public Declaration getDeclaration(String value) {
        if (getDeclarationByLogin(value) != null)
            return getDeclarationByLogin(value);
        if (getDeclarationByUIDEnCours(value) != null)
            return getDeclarationByUIDEnCours(value);
        return null;
    }
}
