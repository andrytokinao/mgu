package com.linkeo.si.gestusr.actions;

import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class MailBoxModification extends AbstractAction implements DepartUserAction {
    private final int priority = 20;

    private String[] params = {};

    public String[] getParams() {
        return params;
    }

    @Override
    public void init(Long idDeclaration, String jsonParameters) {

    }

    @Override
    public void execute() {
        result = true;
    }

    @Override
    public int getPriority() {
        return priority;
    }

}

