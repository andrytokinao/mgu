package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.Actionstate;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by wfarhat on 12/05/2015.
 */
public class ActionServiceImp implements ActionService {

    @Inject
    private Session session;
    private boolean isInjectedSession = false;

    @Override
    public void addAction(Action action) {
        session.save(action);
    }

    @Override
    public void updateActionState(Long idAction, String newState) {
        String hqlUpdate;
        hqlUpdate = "update Action a set a.etat = :newState where a.id = :idAction ";
        int updatedEntities = session.createQuery(hqlUpdate)
                .setString("newState", newState)
                .setString("idAction", String.valueOf(idAction))
                .executeUpdate();
    }

    @Override
    public void updateMessage(Long idAction, String newMessage) {
        String hqlUpdate;
        hqlUpdate = "update Action a set a.message = :newMessage where a.id = :idAction ";
        int updatedEntities = session.createQuery(hqlUpdate)
                .setString("newMessage", newMessage)
                .setString("idAction", String.valueOf(idAction))
                .executeUpdate();
    }

    @Override
    public List<Action> findAllActionsOfDeclaration(Declaration declaration) {
        final List<String> states = new ArrayList<>();
        return session.createCriteria(Action.class)
                .add(Restrictions.eq("declaration", declaration))
                .addOrder(Order.asc("priorite"))
                .list();
    }

    @Override
    public List<Action> findUnfinishedActionsOfDeclaration(Declaration declaration) {
        final List<String> states = new ArrayList<>();
        states.add(Actionstate.TODO.toString());
        states.add(Actionstate.ERROR.toString());
	    return session.createCriteria(Action.class)
	            .add(Restrictions.in("etat", states))
	            .add(Restrictions.eq("declaration", declaration))
	            .addOrder(Order.asc("priorite"))
	            .list();
    }

    @Override
    public List<Action> findDelayedActionsOfDeclaration(Declaration declaration) {
        final List<String> states = new ArrayList<>();
        states.add(Actionstate.DELAYED.toString());
        return session.createCriteria(Action.class)
                .add(Restrictions.in("etat", states))
                .add(Restrictions.ge("declaration", declaration))
                .addOrder(Order.asc("priorite"))
                .list();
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
}
