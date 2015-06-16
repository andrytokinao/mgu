package com.linkeo.si.gestusr.actions;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.Utils;

import java.util.Date;

/**
 * Created by wfarhat on 16/06/2015.
 */

public class Test {
    public static void main(String[] args) {
        Declaration declaration = new Declaration();
        DeclarationDataBean declarationDataBean=new DeclarationDataBean();
        declaration.setDateCreation(new Date());
        declaration.setState(DeclarationState.STANDBY.toString());
        declaration.setUidCreateur("wfarhat");
        declaration.setJiraTicket("SUPINT-8369");
        declarationDataBean.setTelLinkeo("00330782590266");
        declaration.setUidUser("wfarhat");
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        declarationDataBean.setZone("5");
        declarationDataBean.setDateBeginLinkeo(new Date());
        declarationDataBean.setPersonalMail("walid.farhat@linkeo.com");
        declarationDataBean.setHardware("PC portale");
        declaration.setDonnees(gson.toJson(declarationDataBean).toString());
        Utils util=new Utils();
        util.updateDescriptionOfTicket(declaration);
    }
}
