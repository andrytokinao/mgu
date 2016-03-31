package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.Actionstate;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by wfarhat on 12/05/2015.
 */
@Repository
public class ActionService extends GenericDAO<Action> {

    @Autowired
    public ActionService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    public void updateActionState(Long idAction, String newState) {
        String hqlUpdate;
        hqlUpdate = "update Action a set a.etat = :newState where a.id = :idAction ";
        int updatedEntities = getSession().createQuery(hqlUpdate)
                .setString("newState", newState)
                .setString("idAction", String.valueOf(idAction))
                .executeUpdate();
    }

    public List<Action> findAllActionsOfDeclaration(Declaration declaration) {
        final List<String> states = new ArrayList<>();
        return getSession().createCriteria(Action.class)
                .add(Restrictions.eq("idDeclaration", declaration.getId()))
                .addOrder(Order.asc("priorite"))
                .list();
    }

    public List<Action> findUnfinishedActionsOfDeclaration(Declaration declaration) {
        final List<String> states = new ArrayList<>();
        states.add(Actionstate.TODO.toString());
        states.add(Actionstate.DELAYED.toString());
        states.add(Actionstate.ERROR.toString());
	    return getSession().createCriteria(Action.class)
	            .add(Restrictions.in("etat", states))
	            .add(Restrictions.eq("idDeclaration", declaration.getId()))
	            .addOrder(Order.asc("priorite"))
	            .list();
    }

    public List<Action> findDelayedActionsOfDeclaration(Declaration declaration) {
        final List<String> states = new ArrayList<>();
        states.add(Actionstate.DELAYED.toString());
        return getSession().createCriteria(Action.class)
                .add(Restrictions.in("etat", states))
                .add(Restrictions.ge("idDeclaration", declaration.getId()))
                .addOrder(Order.asc("priorite"))
                .list();
    }
}
