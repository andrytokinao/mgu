package com.linkeo.si.gestusr.pages;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.corelib.components.DateField;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.apache.tapestry5.services.Request;
import org.springframework.ldap.NameNotFoundException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by wfarhat on 10/06/2015.
 */
@Import(stylesheet = {"context:css/js.css","context:mybootstrap/css/bootstrap.css","context:mybootstrap/css/bootstrap-responsive.css"})
public class DeclarationDepart {



    @Property
    private DateField dateDepart;



    @SessionState
    @Property
    private boolean modeUpdate;

    @Property
    @Persist
    private List<People> allUsers;

    @Inject
    private ComponentResources componentResources;


    @InjectPage
    private AffectDateDepart affectDateDepart;

    @Component
    private Zone usersZone;

    @Inject
    private org.slf4j.Logger logger;

    @Property
    @Persist
    private String filter;

    @Property
    @SessionState
    private People people;

    @Inject
    @SessionState
    private Request request;


    @Inject
    private PeopleDao pdao;

    @Inject
    private CommercialDao commercialDao;
    @Inject

    private JobsDao jdao;

    @Inject
    private Messages messages;

    @Inject
    private BeanModelSource beanModelSource;


    void setupRender() {
        allUsers= prepareUsersList();
        modeUpdate=false;
    }
    public BeanModel<People> getUserModel(){
        BeanModel<People> usersModel = beanModelSource.createDisplayModel(People.class,messages);
        usersModel.add(GestusrConstants.action,null);
        usersModel.include("firstName","lastName","email","uid","telephoneNumber",GestusrConstants.action);
        return usersModel;
    }


    public String getDateDepart(String uid){
        List<Commercial>  listCommercial=commercialDao.findByProperty("uidCommercial",uid);
        SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yy");
        if(listCommercial.size()>0){
           return  listCommercial.get(0).getDateDepart()!=null ? formater.format(listCommercial.get(0).getDateDepart()): null;
        }
        return null;
    }


    @OnEvent(component="onChangeFilter")
    Object onChangeFilter(){
        if (filter == null) {
            filter = "";
        }
        this.filter = filter;
        allUsers.clear();
        logger.debug("ok");
        return request.isXHR() ? usersZone.getBody() : null;
    }




    private List<People> prepareUsersList() {
        /*
         * todo optimisation
         */
        List<People> ret = new ArrayList<>();
        List<String> dnOfPeoples;
        People p;
        Jobs job = jdao.findByPrimaryKey(JobsList.TPE.getLdapId());
        dnOfPeoples = job.getMembers();
        job = jdao.findByPrimaryKey(JobsList.CDS.getLdapId());
        dnOfPeoples.addAll(job.getMembers());
        job = jdao.findByPrimaryKey(JobsList.DOMTOM.getLdapId());
        dnOfPeoples.addAll(job.getMembers());
        for(String dn : dnOfPeoples ){
           try{
               p = pdao.findByUid(extractUidFromDn(dn));
               if(p!=null) {
                   List<Commercial> listCommercial = commercialDao.findByProperty("uidCommercial", p.getUid());
                   if (listCommercial.size() > 0) {
                       if (listCommercial.get(0).getDateDepart()==null) {
                           ret.add(p);
                       }
                   }
               }
           } catch(Exception e){
               logger.error("Exception occurred", e);
           }
        }

        return ret;
    }

    AffectDateDepart  onActionFromDisplayEditDateExit(String  uid) {
        try {
            people = pdao.findByUid(uid);
            logger.debug("peole found : uid= "+people.getUid());
            modeUpdate = true;
            return affectDateDepart;
        } catch (NameNotFoundException e) {
            logger.debug("user not found in ldap with uid =" + uid + ". " + e.getMessage());
            return null;
        }
    }

    private String  extractUidFromDn(String dn){
        String ret= StringUtils.split(dn,',')[0];
        return  ret.substring(4,ret.length());
    }

    }


