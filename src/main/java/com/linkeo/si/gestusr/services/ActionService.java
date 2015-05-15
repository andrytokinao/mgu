package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.entities.Action;

/**
 * Created by wfarhat on 12/05/2015.
 */

public interface ActionService {
    public void addAction(Action action);
    public void updateActionState(Long idAction,String state);
    public void updateMessage(Long idAction,String newMessage);
}
