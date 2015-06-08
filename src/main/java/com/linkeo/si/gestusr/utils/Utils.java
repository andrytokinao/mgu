package com.linkeo.si.gestusr.utils;

import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.jira.ws.services.beans.TicketUserCreationDataBean;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;

/**
 * Created by wfarhat on 04/06/2015.
 */
public class Utils {
    /** The logger. */
    protected final Logger logger = Logger.getLogger(getClass());

    /*
     * todo
     * change the implémentation of this method to be more intelligent and get more informations about
     * the strategy to be applicated
     */
    public static  String generatePassword(){
        return ("12345");
    }

    public static String generateDescription(Declaration declaration, DeclarationDataBean declarationDataBean){

        StringBuilder descrption=new StringBuilder("");
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");
        /*
         * to do
         * appel generateDescription of class Utils
         */
        descrption.append("Date d'arrivée : *" + formater.format(declarationDataBean.getDateBeginLinkeo())+"*\\\\");
        /*
         * to do add other element of description
         */
       if(StringUtils.isNotBlank(declaration.getUidUser())){
            descrption.append("LDAP (copier les droits de ) ||____Fait____|| \\\\ | uid (*"+ declaration.getUidUser()+"* | {color:red}(X){color} | \\\\");
        }
        return descrption.toString();
}
        public void updateDescriptionOfTicket(Declaration declaration, DeclarationDataBean declarationDataBean){
            TicketUserCreationDataBean ticketdata;

            String description= Utils.generateDescription(declaration,declarationDataBean);

            String u;
            JSONObject reslutExecuteService;
            String ticketKey;
            String res;
            try{
                ticketdata=new TicketUserCreationDataBean(declaration.getJiraTicket(),description,null,null);
                JSONObject data=JSONObject.fromObject(ticketdata);

                u= GestusrConstants.PREFIX_URL_CREATE_TICKET+""+ URLEncoder.encode(data.toString(), "UTF-8");
                logger.debug(u);
                URL url = new URL(u);
                URLConnection connection = (URLConnection)url.openConnection() ;
                InputStream i= connection.getInputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(i));
                StringBuffer s = new StringBuffer();
                String line;
                boolean testFind=false;
                while ((line = br.readLine()) != null) {
                    reslutExecuteService= JSONObject.fromObject(line);
                    res=reslutExecuteService.get("result").toString();
                    ticketKey=reslutExecuteService.get("message").toString();
                    if(StringUtils.equalsIgnoreCase(res, "true")){
                        logger.info("Ticket updated  key "+ticketKey);
                        declaration.setJiraTicket(ticketKey);
                    } else{
                        logger.error("Errror while updating  Ticket");
                        logger.error(ticketKey);
                    }
                    logger.debug("le resultat d'execusion de webservice est " + res);
                }

            } catch (Exception e){
                logger.error("Errror while calling the webservice of ticket update");
                logger.error(e.getMessage());
                e.printStackTrace();
            }
        }
}
