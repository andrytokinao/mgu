package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.jira.ws.services.beans.UserDataBean;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class JiraUtilisateurCreation extends AbstractAction implements CreateUserAction{
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Inject
    @Autowired
    private DeclarationService declarationService;

    private String[] params={GestusrConstants.declarationDataBeanPersonalMail,GestusrConstants.declarationDataBeanfirstName,GestusrConstants.declarationDataBeanLastName} ;
    public  String[] getParams() {
        return params;
    }


    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration=idDeclaration;
        this.donneesAction=jsonParameters;
    }

    @Override
    public void execute() {
        Declaration declaration=declarationService.findDeclarationByIdCreate(idDeclaration);
        String fullName;
        String password;
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        String u;
        String res;
        JSONObject reslutExecuteService;
        if(declaration!=null){
            if(StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString())
                    && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString(),"null")
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString())
                    &&StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString())){
                    fullName=jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString()+" "+jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString();
                    password= Utils.generatePassword();
                    UserDataBean userDataBean=new UserDataBean(declaration.getUidUser(),jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString(),fullName,password);
                    /*
                     * call webservice of crating user in jira
                     */
                JSONObject dataUser=JSONObject.fromObject(userDataBean);
                try{
                    u=GestusrConstants.PREFIX_URL_CREATE_USER+""+ URLEncoder.encode(dataUser.toString(),"UTF-8");
                    log.debug(u);
                    URL url = new URL(u);
                    URLConnection  connection = (URLConnection)url.openConnection() ;
                    InputStream i= connection.getInputStream();
                    BufferedReader br = new BufferedReader(new InputStreamReader(i));
                    StringBuffer s = new StringBuffer();
                    String line;
                    boolean testFind=false;
                    while ((line = br.readLine()) != null) {
                        reslutExecuteService=JSONObject.fromObject(line);
                        res=reslutExecuteService.get("result").toString();
                        if(StringUtils.equalsIgnoreCase(res,"true")){
                            log.info("add User to jira : success");
                            message="add User to jira : success";
                            result=true;
                        } else{
                            log.error("Errror while executing  JiraUtilisateur Creation : result false of webservice");
                            message="Errror while executing  JiraUtilisateur Creation : result false of webservice";
                            result=false;
                        }
                        log.info("le resultat d'execusion de webservice est "+res);
                    }
                } catch (Exception e){
                    log.error("Errror while executing  JiraUtilisateur Creation: exception when calling the webservice");
                    log.error(e.getMessage());
                    e.printStackTrace();
                    message="Errror while executing  JiraUtilisateur Creation: exception when calling the webservice "+e.getMessage();
                    result=false;
                }

            } else{
                log.error("Errror while executing  JiraUtilisateur Creation:  declaration with id = "+declaration.getId()+"email, firstname or lastname should be mentioned");
                //log.error(e.getMessage());
                message="Errror while executing  JiraUtilisateur Creation:  declaration with id = "+declaration.getId()+"email, firstname or lastname should be mentioned";
                result=false;
            }
        } else {
            log.error("Errror while executing  JiraUtilisateur Creation:  declaration with id = "+declaration.getId()+"not found");
            //log.error(e.getMessage());
            message="Errror while executing  JiraUtilisateur Creation:  declaration with id = "+declaration.getId()+"not found";
            result=false;
        }

    }
}
