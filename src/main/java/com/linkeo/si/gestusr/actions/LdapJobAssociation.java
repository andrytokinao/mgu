package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.utils.GestusrConstants;

/**
 * Created by wfarhat on 13/05/2015.
 */
public class LdapJobAssociation extends AbstractAction implements  CreateUserAction {
    private final int   priority = 20;
    public static final String[] params={GestusrConstants.declarationDataBeanfirstName,GestusrConstants.declarationDataBeanLastNme} ;

    @Override
    public void init(int idDeclaration, String jsonParameters) {

    }

    @Override
    public void execute() {

    }

    @Override
    public int  getPriority(){
        return priority;
    }
}
