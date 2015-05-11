package com.linkeo.si.gestusr.pages;


/**
 * Created by wfarhat on 06/05/2015.
 */

import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.entities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationServices;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.GridDataBean;
import net.sf.json.JSONObject;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.EventContext;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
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

@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"},library = {"context:mybootstrap/js/bootstrap.js"})
public class Index
{
    @Inject
    private PeopleDao pdao;

    @Inject
    private DeclarationServices declarationServices;

    @Inject
    private JavaScriptSupport javaScriptSupport;


    @Property
    private GridDataBean gridDataBean;

    @Inject
    private  SecurityService securityService;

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

        List<GridDataBean> ret = new ArrayList<GridDataBean>();
        List<Declaration> declarations = declarationServices.getTraitedDeclarationsOfLastMonth();
        for(Declaration d:declarations){
            GridDataBean gridDataBean=new GridDataBean();
            gridDataBean.setDateCreation(d.getDateCreation());
            gridDataBean.setDateTraitement(d.getDateTraitement());
            gridDataBean.setIdDeclaration(d.getId());
            /*
             * todo extraire le nom et prenom de commerciale
             */
            gridDataBean.setNameCreateur(pdao.findByUid(d.getUidCreateur())!=null ? pdao.findByUid(d.getUidCreateur()).getFirstName()+""+pdao.findByUid(d.getUidCreateur()).getLastName():null);
            gridDataBean.setUidCreateur(d.getUidCreateur());
            ret.add(gridDataBean);
        }
        return ret;
    }




    public  BeanModel<GridDataBean> getDeclarationInProgressdModel(){
        BeanModel<GridDataBean> gridDataBeanInProgressdModel = beanModelSource.createDisplayModel(GridDataBean.class,messages);
        gridDataBeanInProgressdModel.include("uidCreateur","nameCreateur", "nameUser","dateCreation","ticketKey");
        return gridDataBeanInProgressdModel;
    }

    @CommitAfter
    public List<GridDataBean> getListDeclarationsraitementInProgress(){

        List<GridDataBean> ret = new ArrayList<GridDataBean>();
        List<Declaration> declarations = declarationServices.getInProgressDeclarations();
        for(Declaration d:declarations){
            GridDataBean gridDataBean=new GridDataBean();
            gridDataBean.setDateCreation(d.getDateCreation());
            gridDataBean.setDateTraitement(d.getDateTraitement());
            gridDataBean.setIdDeclaration(d.getId());
            /*
             * todo extraire le nom et prenom de commerciale
             */
            gridDataBean.setNameCreateur(pdao.findByUid(d.getUidCreateur())!=null ? pdao.findByUid(d.getUidCreateur()).getFirstName()+""+pdao.findByUid(d.getUidCreateur()).getLastName():null);
            gridDataBean.setUidCreateur(d.getUidCreateur());
            ret.add(gridDataBean);
        }
        return ret;
    }



    public  BeanModel<GridDataBean> getDeclarationForValidationModel(){
        BeanModel<GridDataBean> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(GridDataBean.class,messages);
        gridDataBeanForValidationModel.add("action",null);
        gridDataBeanForValidationModel.include("uidCreateur","nameCreateur", "nameUser","dateCreation","ticketKey","action");
        return gridDataBeanForValidationModel;
    }


    public List<GridDataBean> getListDeclarationForValidation(){

        List<GridDataBean> ret = new ArrayList<GridDataBean>();
        List<Declaration> declarations = declarationServices.getStandByDeclarations();
        for(Declaration d:declarations){
            GridDataBean gridDataBean=new GridDataBean();
            gridDataBean.setDateCreation(d.getDateCreation());
            gridDataBean.setDateTraitement(d.getDateTraitement());
            gridDataBean.setIdDeclaration(d.getId());
            /*
             * todo extraire le nom et prenom de commerciale
             */
            gridDataBean.setNameCreateur(pdao.findByUid(d.getUidCreateur())!=null ? pdao.findByUid(d.getUidCreateur()).getFirstName()+""+pdao.findByUid(d.getUidCreateur()).getLastName():null);
            gridDataBean.setUidCreateur(d.getUidCreateur());
            ret.add(gridDataBean);
        }
        return ret;
    }





}
