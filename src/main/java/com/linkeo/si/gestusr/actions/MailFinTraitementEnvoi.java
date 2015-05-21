package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.utils.GestusrConstants;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class MailFinTraitementEnvoi extends AbstractAction implements  CreateUserAction {

    private final int   priority = 90;
    public static final String[] params={GestusrConstants.declarationDataBeanfirstName,GestusrConstants.declarationDataBeanLastNme} ;


    @Override
    public void init(Long idDeclaration, String jsonParameters) {

    }

    @Override
    public void execute() {

    }

    @Override
    public int  getPriority(){
        return this.priority;
    }
}
