package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;

import java.util.List;

/**
 * Created by wfarhat on 12/05/2015.
 */

public interface ActionService {
    public void addAction(Action action);

    public void updateActionState(Long idAction, String state);

    public void updateMessage(Long idAction, String newMessage);

    public List<Action> findAllActionsOfDeclaration(Declaration declaration);

    public List<Action> findUnfinishedActionsOfDeclaration(Declaration declaration);

   public List<Action> findDelayedActionsOfDeclaration(Declaration declaration);

    public void clear();
}
