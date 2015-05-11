package com.linkeo.si.gestusr.pages;


/**
 * Created by wfarhat on 06/05/2015.
 */

import com.linkeo.si.gestusr.utils.GridDataBean;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.EventContext;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.BeanModelSource;
import org.apache.tapestry5.services.ajax.AjaxResponseRenderer;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Start page of application testTapestry.
 */
@Import(stylesheet = { "context:css/js.css"})

public class Index
{

    @Inject
    private JavaScriptSupport javaScriptSupport;


    @Property
    private GridDataBean gridDataBean;


    @Inject
    private Logger logger;

    @Inject
    private AjaxResponseRenderer ajaxResponseRenderer;

    @Property
    @Inject
    @Symbol(SymbolConstants.TAPESTRY_VERSION)
    private String tapestryVersion;

    public Index() {
    }


    void afterRender() {
        //javaScriptSupport.require("bootstrap/tab");
    }

    @Inject
    private BeanModelSource beanModelSource;

    @Inject
    private Messages messages;



	 /*
	  * construire un modèle pour la liste des GridDataBeans traitées
	  */

    void setupRender() {
        GridDataBean d=new GridDataBean();
    }



    public  BeanModel<GridDataBean> getDeclarationTraitedModel(){
        BeanModel<GridDataBean> gridDataBeanTraitedModel = beanModelSource.createDisplayModel(GridDataBean.class,messages);
        gridDataBeanTraitedModel.include("uidCreateur","nameCreateur", "nameUser","dateCreation","dateCreation","ticketKey","dateTraitement");
        return gridDataBeanTraitedModel;
    }

    public List<GridDataBean> getListtraitedDeclarations(){
    	 /*
    	  * todo : à moifier:récupérer la liste des déclarations é valider
    	  */
        List<GridDataBean> listtraitedGridDataBeans=new ArrayList<GridDataBean>();
        GridDataBean gridDataBean= new GridDataBean();
        gridDataBean.setDateCreation(new Date());
        gridDataBean.setIdDeclaration((long) 1);
        gridDataBean.setDateTraitement(new Date());
        gridDataBean.setNameCreateur("walid Farhat");
        gridDataBean.setNameUser("walid Farhat");
        gridDataBean.setUidCreateur("wfarhat");
        listtraitedGridDataBeans.add(gridDataBean);
        return listtraitedGridDataBeans;
    }




    public  BeanModel<GridDataBean> getDeclarationInProgressdModel(){
        BeanModel<GridDataBean> gridDataBeanInProgressdModel = beanModelSource.createDisplayModel(GridDataBean.class,messages);
        gridDataBeanInProgressdModel.include("uidCreateur","nameCreateur", "nameUser","dateCreation","ticketKey");
        return gridDataBeanInProgressdModel;
    }

    public List<GridDataBean> getListDeclarationsraitementInProgress(){
    	 /*
    	  * todo : à moifier:récupérer la liste des déclarations à valider
    	  */
        List<GridDataBean> listGridDataBeansraitementInProgress=new ArrayList<GridDataBean>();
        GridDataBean gridDataBean= new GridDataBean();
        gridDataBean.setDateCreation(new Date());
        gridDataBean.setIdDeclaration((long) 1);
        gridDataBean.setDateTraitement(new Date());
        gridDataBean.setNameCreateur("walid Farhat");
        gridDataBean.setNameUser("walid Farhat");
        gridDataBean.setUidCreateur("wfarhat");
        listGridDataBeansraitementInProgress.add(gridDataBean);
        return listGridDataBeansraitementInProgress;
    }



    public  BeanModel<GridDataBean> getDeclarationForValidationModel(){
        BeanModel<GridDataBean> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(GridDataBean.class,messages);
        gridDataBeanForValidationModel.add("action",null);
        gridDataBeanForValidationModel.include("uidCreateur","nameCreateur", "nameUser","dateCreation","ticketKey","action");
        return gridDataBeanForValidationModel;
    }


    public List<GridDataBean> getListDeclarationForValidation(){
    	 /*
    	  * todo :  moifier:récupérer la liste des déclarations à valider
    	  */
        List<GridDataBean> listGridDataBeanForValidation=new ArrayList<GridDataBean>();
        GridDataBean gridDataBean= new GridDataBean();
        gridDataBean.setDateCreation(new Date());
        gridDataBean.setIdDeclaration((long) 1);
        gridDataBean.setDateTraitement(new Date());
        gridDataBean.setNameCreateur("walid Farhat");
        gridDataBean.setNameUser("walid Farhat");
        gridDataBean.setUidCreateur("wfarhat");
        listGridDataBeanForValidation.add(gridDataBean);

        return listGridDataBeanForValidation;
    }





}
