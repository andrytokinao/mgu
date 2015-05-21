package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by wfarhat on 12/05/2015.
 */
public class ActionServiceImp implements  ActionService{

    @Inject
    private Session session;

    @Override
    public void addAction(Action action) {
        session.save(action) ;
    }

    @Override
    public void updateActionState(Long idAction, String newState) {
        String hqlUpdate;
        hqlUpdate = "update Action a set a.state = :newState where a.id = :idAction ";
        int updatedEntities = session.createQuery(hqlUpdate)
                .setString("newState", newState )
                .setString("idAction", String.valueOf(idAction ))
                .executeUpdate();
    }
    
    @Override
    public void updateMessage(Long idAction, String newMessage) {
        String hqlUpdate;
        hqlUpdate = "update Action a set a.message = :newMessage where a.id = :idAction ";
        int updatedEntities = session.createQuery(hqlUpdate)
                .setString("newMessage", newMessage )
                .setString("idAction", String.valueOf(idAction ))
                .executeUpdate();
    }

    @Override
     public List<Action> finActionsOfDeclaration(Declaration declaration) {
        final List<String> states= new ArrayList<>();
        states.add(Actionstate.TODO.toString());
        states.add(Actionstate.ERROR.toString());
        List<Action> actions = session.createCriteria(Action.class)
                .add(Restrictions.in("etat", states))
                .add(Restrictions.ge("idDeclaration", declaration.getId()))
                .addOrder(Order.asc("priorite"))
                .list();
        return actions;
    }

}
