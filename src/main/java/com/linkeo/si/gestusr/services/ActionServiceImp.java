package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.entities.Action;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;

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

}
