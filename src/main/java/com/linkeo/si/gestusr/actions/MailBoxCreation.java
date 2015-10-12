package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.utils.GestusrConstants;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class MailBoxCreation extends AbstractAction implements  CreateUserAction{

    private String[] params={GestusrConstants.declarationDataBeanLinkeoMail} ;
    public  String[] getParams() {
        return params;
    }


    @Override
    public void init(Long idDeclaration, String jsonParameters) {

    }

    @Override
    public void execute() {
        result = true;
    }
}
