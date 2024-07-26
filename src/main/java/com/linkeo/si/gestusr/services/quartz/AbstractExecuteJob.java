package com.linkeo.si.gestusr.services.quartz;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.BureauDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.si.jiraClientConnector.JiraClientConnector;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.Date;
import java.util.List;

import static com.linkeo.si.gestusr.utils.GestusrConstants.*;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

/**
 * Created by tvillard on 11/09/2015.
 */
public abstract class AbstractExecuteJob extends QuartzJobBean implements StatefulJob, InterruptableJob {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    protected abstract List<Declaration> getDeclarationsEnCours(DeclarationService declarationService, JobExecutionContext context);

    @Override
    public void interrupt() throws UnableToInterruptJobException {

    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        StringBuilder builder = new StringBuilder();
        try {
            ActionService actionService = GestusrContext.getApplicationContext(context).getBean(ActionService.class);
            DeclarationService declarationService = GestusrContext.getApplicationContext(context).getBean(DeclarationService.class);
            if (actionService != null && declarationService != null) {
                int minPriority = 0;
                List<Declaration> declarationEncours = getDeclarationsEnCours(declarationService, context);
                for (Declaration declaration : declarationEncours) {
                    try {
                        MDC.put("declaration", declaration.getId().toString());
                        log.info("Begin processing Declaration#" + declaration.getId());

                        // in dev and it envs, avoid to process oldest pending declarations
                        if (!CoreUtils.isEnvProd() && declaration.getDateCreation() != null && declaration.getDateCreation().before(DateUtils.addDays(new Date(), -7))) {
                            log.info("Env is not prod and declaration was created more than 7 days ago. Skipping.");
                            continue;
                        }

                        List<Action> actions = actionService.findUnfinishedActionsOfDeclaration(declaration);
                        int compteur = 0;
                        boolean hasError = false;
                        boolean delayed = false;
                        String actionName;
                        String line;
                        for (Action action : actions) {
                            if (action.getEtat().equals(Actionstate.DELAYED.toString())) {
                                delayed = true;
                                break;
                            }

                            compteur++;

                            if (!delayed && (!hasError || (hasError && action.getPriorite() == minPriority))) {
                                Class<AbstractAction> act = (Class<AbstractAction>) Class.forName(action.getType());
                                AbstractAction actionManager = GestusrContext.getApplicationContext(context).getBean(act);
                                actionName = actionManager.getClass().getSimpleName();
                                try {
                                    String donnees = action.getDonnees();
                                    if (donnees.contains("\"uid\":null"))
                                        donnees = donnees.replace("\"uid\":null","\"uid\":"+ declaration.getUidUser());
                                    actionManager.init(declaration.getId(), donnees);
                                    log.info("Executing Action#" + action.getId());
                                    actionManager.execute();
                                    action.setMessage(actionManager.getExecutionMessage());
                                    log.info(String.valueOf(actionManager.getExecutionResult()));
                                    if (actionManager.getExecutionResult()) {
                                        actionService.updateActionState(action, Actionstate.DONE.toString());
                                    } else {
                                        actionService.updateActionState(action, Actionstate.ERROR.toString());
                                        hasError = true;
                                        minPriority = action.getPriorite();
                                        String type;
                                        JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
                                        Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                                        type = StringUtils.equalsIgnoreCase(declaration.getType(), "CREATE") ? "ARRIVEE" : (leavingDate == null ? "MODIF" : "DEPART");
                                        line = "déclaration#" + declaration.getId() + " | type=" + type + " | action=" + actionName + " | uid=" + declaration.getUidUser() + " | errorMessage=" + action.getMessage() + (!type.equalsIgnoreCase("ARRIVEE") ? "\n" : "");
                                        builder.append(line);
                                    }
                                } finally {
                                    log.info("End action " + actionManager.getClass().getSimpleName() + " for declaration#" + declaration.getId() + ": " +
                                            (actionManager.getExecutionResult() ? "success" : "failure") +
                                            (StringUtils.isNotBlank(actionManager.getExecutionMessage()) ? ". Message: " + actionManager.getExecutionMessage() : ""));
                                }
                            } else {
                                log.debug("Skipping Action#" + action.getId() + " / " + action.getType() + ": hasError=" + hasError + " priorite=" + action.getPriorite() + " vs minPriority=" + minPriority);
                            }
                        }

                        if (delayed) {
                            log.info("Declaration#" + declaration.getId() + " is delayed. Ignoring.");
                            continue;
                        }

                        //Les infos de la declaration ont peut etre ete modifiées, on refresh l'objet
                        declarationService.getHibernateTemplate().refresh(declaration);

                        JiraClientConnector jiraClientConnector = GestusrContext.getApplicationContext(context).getBean(JiraClientConnector.class);
                        jiraClientConnector.login(JiraClientConnector.DEFAULT_SOAP_JIRA_USER, JiraClientConnector.DEFAULT_SOAP_JIRA_PWD);
                        boolean isDepart = Utils.isDepartDeclaration(declaration);
                        PeopleDao peopleDao = GestusrContext.getApplicationContext(context).getBean(PeopleDao.class);
                        ZoneDao zoneDao = GestusrContext.getApplicationContext(context).getBean(ZoneDao.class);
                        BureauDao bureauDao = GestusrContext.getApplicationContext(context).getBean(BureauDao.class);
                        OrganisationDao organisationDao = GestusrContext.getApplicationContext(context).getBean(OrganisationDao.class);
                        if (StringUtils.isBlank(declaration.getJiraTicket()) && (declaration.getType().equals(TypeDeclaration.CREATE.toString()) || isDepart)) {
                            //Possible problème lors de la création de la déclaration. On créé le ticket à la volée
                            JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
                            Zone zone = null;
                            int idZone = getDataBeanZone(jsonObject);
                            if (idZone > 0) {
                                zoneDao.findById(idZone);
                            }
                            Bureau bureau = null;
                            int idBureau = getDataBeanIdBureau(jsonObject);
                            if (idBureau > 0) {
                                bureau = bureauDao.findById(idBureau);
                            }
                            if (zone != null) {
                                Organisation orga;
                                try {
                                    orga = organisationDao.findById(zone.getOrgznisationId());
                                } catch (Exception e) {
                                    orga = null;
                                }
                                if (declaration.getType().equals(TypeDeclaration.CREATE.toString())) {
                                    Utils.createTicketArrivee(jiraClientConnector, declaration, zone, bureau, orga, actionService);
                                } else if (isDepart) {
                                    Utils.createTicketDepart(jiraClientConnector, declaration, zone, bureau, orga, actionService);
                                }
                            }
                        }

                        /*
                         * update Ticket if we enter  to the loop
                         */
                        if (compteur > 0 && declaration.getJiraTicket() != null) {
                            Utils.updateDescriptionOfTicket(declaration, actionService, peopleDao, jiraClientConnector);
                        }

                        if (!hasError && declaration.getId() != Utils.ID_DECLARATION_SENDING_ACCESS) {
                            declaration.setState(DeclarationState.TRAITEE.toString());
                            declaration.setDateTraitement(new Date());
                            declarationService.update(declaration);
                            log.info("State of declaration#" + declaration.getId() + " changed to " + DeclarationState.TRAITEE.toString());
                        }
                    } catch (Exception e) {
                        log.error("Exception occurred", e);
                    } finally {
                        log.info("End processing Declaration#" + declaration.getId());
                        MDC.remove("declaration");
                    }
                }
            } else {
                log.error("Error while extracting Service declarationService or actionService");
            }

        } catch (Exception e) {
            log.error("Exception occurred", e);
        } finally {
            if (StringUtils.isNotEmpty(builder.toString())) {
                String receiver;
                if (CoreUtils.isEnvProd()) {
                    receiver = GestusrConstants.EMAIL_SUPPORT;
                } else {
                    receiver = GestusrConstants.EMAIL_DEV;
                }
                Utils.sendEmail(SEND_MAIL_REPORT_FROM, receiver, EMAIL_SUPPORT_SUBJECT, builder.toString());
            }
        }
    }
}
