package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.CreateUserAction;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.si.gestusr.utils.tapestry.JobsEncoder;
import com.linkeo.si.gestusr.utils.tapestry.JobsModel;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class EditDeclaration {
    private Logger logger = Logger.getLogger(getClass());
    private static final String saveSubmitTypeAction = "saveSubmitType";
    private static final String validateSubmitTypeAction = "validateSubmitType";
    private static final String exitSubmitTypeAction = "exitSubmitType";
    private String action;

    @Property
    @SessionState
    private boolean editFlag;

    @InjectPage
    private Index index;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private ActionService actionService;

    @SessionState
    @Property
    private Declaration declaration;

    @Component(id = "saveSubmitType")
    private Submit saveSubmitType;

    @Component(id = "validateSubmitType")
    private Submit validateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;

    @Component(id = "editDeclarationsform")
    private Form form;

    @Component
    private FormDeclaration formDeclaration;

    @Inject
    private JobsDao jobsDao;

    private List<Jobs> allJobs;

    @Inject
    private PeopleDao peopleDao;

    private Jobs selectedJob;

    void setupRender() {
        logger.info("editFlag= " + editFlag);
        logger.info("Initialisation de la page editDeclaration");

        formDeclaration.setDeclaration(declaration);
        People user = peopleDao.findByUid(declaration.getUidCreateur());

        allJobs = jobsDao.findByOu(user.getOu());
        if (allJobs.isEmpty()) {
            //En prod, avec un manager qui a cree l'utilisateur, cela ne devrait pas arriver
            allJobs = new ArrayList<Jobs>();
            allJobs.add(jobsDao.findByPrimaryKey(JobsList.TPE.getJob()));
            allJobs.add(jobsDao.findByPrimaryKey(JobsList.CDS.getJob()));
            allJobs.add(jobsDao.findByPrimaryKey(JobsList.DOMTOM.getJob()));
        }
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
        String job = declarationDataBean.getJob();
        if (job != null && !job.isEmpty()) {
            selectedJob = jobsDao.findByPrimaryKey(job);
        } else {
            selectedJob = allJobs.get(0);
        }
    }

    void onActivate() {

    }

    void onValidateFromEditDeclarationsform() {

//			 if(StringUtils.equals(action, saveSubmitTypeAction)){
//	        	 /*
//	        	  todo
//	              * validation fields after clicked save
//	              */
//
//				 if (declarationDataBean.getFirstName()==null){
//
//			            form.recordError(firstNameFild,"First Name is required.");
//					}
//
//	         } else
        if (StringUtils.equals(action, validateSubmitTypeAction)) {
                 /*
                   * todo
	              * validation of fields  after clicked validate
	              */

//            if (formDeclaration.getDeclarationDataBean().getJob() == null) {
//                form.recordError(jobs, "job is required");
//            } else {
            editFlag = false;
            // }
        }
    }


    @CommitAfter
    Index onSuccess() {
        Utils utils = new Utils();
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        declarationDataBean.setJob("" + selectedJob.getCn());
        String jsonDecDataBean = gson.toJson(declarationDataBean);

        if (StringUtils.equals(action, saveSubmitTypeAction)) {
                 /*
                  * opérations after clicked save
	              */

            if (declaration != null) {
                declaration.setDonnees(jsonDecDataBean);
                declarationService.updateDeclaration(declaration);
                logger.info("update of table delaration with id " + declaration.getId() + "------> Success");
                utils.updateDescriptionOfTicket(declaration);
            } else {
                logger.info("update of table delaration with id " + declaration.getId() + "------> failed");
            }


        } else if (StringUtils.equals(action, validateSubmitTypeAction)) {

	        	 /*
                  * todo
	              * opérations after clicked validate
	              * 1: uppdate declaration table
	              */

            if (declaration != null) {
                     /*
                      * fixme update only  donnees and state
                      */
                declaration.setDonnees(jsonDecDataBean);
                declaration.setState(DeclarationState.VALIDEE.toString());
                declarationService.updateDeclaration(declaration);
                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
                logger.info("action : update of table delaration with id " + declaration.getId() + "------> Success");

                     /*
                     * update Ticket
                     */

                utils.updateDescriptionOfTicket(declaration);

                Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
                Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
                for (Class<? extends AbstractAction> c : allClasses) {
                    Class[] theInterfaces = c.getInterfaces();
                    if (new ArrayList(Arrays.asList(theInterfaces)).contains(CreateUserAction.class)) {
                        logger.debug("interface of the action  " + c.getName() + "  find");
                        try {
                            Object obj = c.newInstance();
                            Method methodgetParams = obj.getClass().getMethod("getParams");
                            Method methodBuildJsonData = obj.getClass().getMethod("buildJsonData", String[].class, String.class);
                            Method methodGetPriority = obj.getClass().getMethod("getPriority");
                            executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams);
                        } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e) {
                            logger.error("Exception occurred", e);
                        }
                    }
                }
                declaration.setState(DeclarationState.EN_COURS.toString());
                declarationService.updateDeclaration(declaration);
                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());

                logger.debug("action : validate delaration with id " + declaration.getId() + "------> success");
            } else {
                logger.info("action : validate delaration with id " + declaration.getId() + "------> failed");
            }
        }
        return index;
    }

    /*
     * méthod to détect the button save clicked
     */
    @OnEvent(component = "saveSubmitType", value = EventConstants.SELECTED)
    void saveSubmitTypeClicked() {
        this.action = saveSubmitTypeAction;
    }

    /*
     * méthod to détect the button validate clicked
     */
    @OnEvent(component = "validateSubmitType", value = EventConstants.SELECTED)
    void validateSubmitTypeClicked() {
        this.action = validateSubmitTypeAction;
    }

    /*
     * méthod to détect the button validate clicked
     */
    @OnEvent(component = "exitSubmitType", value = EventConstants.SELECTED)
    Index exitSubmitTypeClicked() {
        return index;
    }

    /*
     * method to create actions
     */
    private void executeAddActions(Object obj, Declaration declaration, Method methodBuildJsonData, Method methodGetPriority, Method methodgetParams) throws InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Action action = new Action();
        // String ref=....;
        // String message=....;
        JSONObject deonnees = (JSONObject) methodBuildJsonData.invoke(obj, methodgetParams.invoke(obj), declaration.getDonnees().toString());
        Integer prioriy = (Integer) methodGetPriority.invoke(obj);
        action.setPriorite(prioriy);
        action.setEtat(Actionstate.TODO.toString());
        action.setType(obj.getClass().getName());
        action.setDeclaration(declaration);
        declaration.addAction(action);
        action.setDonnees(deonnees.toString());
        actionService.addAction(action);
    }

    public FormDeclaration getFormDeclaration() {
        return formDeclaration;
    }

    public SelectModel getJobsModel() {
        return (new JobsModel(allJobs));
    }

    public JobsEncoder getJobsEncoder() {
        return new JobsEncoder(jobsDao);
    }

    public Jobs getSelectedJobs() {
        return selectedJob;
    }

    public void setSelectedJobs(Jobs selectedJob) {
        this.selectedJob = selectedJob;
    }
}
