package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.Actionstate;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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

    public int updateActionState(Action action, String newState) {
        String hqlUpdate;
        boolean updateDateTraitement = StringUtils.equalsIgnoreCase(newState, Actionstate.DONE.toString());
        hqlUpdate = "update Action a " +
                "set a.etat = :newState, a.message = :message " +
                (updateDateTraitement ? ", a.dateTraitement = :date " : "") +
                (action.getDateDebut() == null ? ", a.dateDebut = :date " : "") +
                "where a.id = :idAction ";
        Query query = getSession().createQuery(hqlUpdate)
                .setString("newState", newState)
                .setString("message", action.getMessage())
                .setString("idAction", String.valueOf(action.getId()));
        if (updateDateTraitement || action.getDateDebut() == null) {
            query.setCalendar("date", Calendar.getInstance());
        }
        int updatedEntities = query.executeUpdate();
        return updatedEntities;
    }

    public Action findById(Long id) {
        return (Action) getSession().createCriteria(Action.class)
                .add(Restrictions.idEq(id))
                .uniqueResult();
    }

    public List<Action> findAllActionsOfDeclaration(Declaration declaration) {
        return getSession().createCriteria(Action.class)
                .add(Restrictions.eq("idDeclaration", declaration.getId()))
                .list();
    }

    public List<Action> findAllActionsOfDeclaration(Long IdDeclaration) {
        final List<String> states = new ArrayList<>();
        return getSession().createCriteria(Action.class)
                .add(Restrictions.eq("idDeclaration", IdDeclaration))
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
                .add(Restrictions.eq("idDeclaration", declaration.getId()))
                .addOrder(Order.asc("priorite"))
                .list();
    }
}
