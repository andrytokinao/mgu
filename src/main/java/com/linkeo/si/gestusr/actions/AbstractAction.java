package com.linkeo.si.gestusr.actions;

import net.sf.json.JSONObject;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by wfarhat on 13/05/2015.
 */


@Repository
public abstract class AbstractAction {

    protected String message;
    protected boolean result;
    protected final int   priority = 20;
    protected String donneesAction;
    protected Long idDeclaration;

    /*
     * todo Il faut spécifier les données partagées récupérés de
     */

    public abstract void  init(Long idDeclaration, String jsonParameters);
    public abstract  void execute();

    public boolean getExecutionResult(){
        return  result;
    }
    public String getExecussionMessage(){
        return message;
    }
    public int  getPriority(){
        return priority;
    }

    public  JSONObject buildJsonData(String[] params,String jsonParameters){
        JSONObject jsonObject=JSONObject.fromObject(jsonParameters);
        Map<String,String> keyValueMap=new HashMap<>();
        for(String param:params){

            keyValueMap.put(param,jsonObject.get(param).toString());
        }
        return JSONObject.fromObject(keyValueMap);
    }

}
