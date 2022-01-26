package com.linkeo.si.gestusr.pages.AccessMail;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.utils.Actionstate;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ComparatorUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.slf4j.Logger;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;

public class AccessMailList {
    @Inject
    private Logger logger;

    @Inject
    ActionService actionService;

    @Property
    Action action;

    @Property
    List<Action> actionList;

    @Inject
    private Messages messages;

    @Inject
    private BeanModelSource beanModelSource;

    void setupRender() {
        actionList = actionService.findAllActionsOfDeclaration(Long.valueOf(0));
        if (CollectionUtils.isEmpty(actionList)) {
            actionList = ListUtils.EMPTY_LIST;
        }
        Collections.sort(actionList, ComparatorUtils.reversedComparator(new BeanComparator("dateDebut")));
    }

    public BeanModel<Action> getActionModel() {
        BeanModel<Action> gridDataBeanForAction = beanModelSource.createDisplayModel(Action.class, messages);
        gridDataBeanForAction.add("uid", null);
        gridDataBeanForAction.add("personalMail", null);
        gridDataBeanForAction.add("dateBeginLinkeo", null);
        gridDataBeanForAction.add("action", null);
        gridDataBeanForAction.include("uid", "personalMail", "dateBeginLinkeo", "dateTraitement", "message", "etat", "action");
        return gridDataBeanForAction;
    }

    public DeclarationDataBean getDeclarationDataBean(Action action) {
        if (action == null || StringUtils.isEmpty(action.getDonnees()))
            return new DeclarationDataBean();
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        DeclarationDataBean declarationDataBean = gson.fromJson(action.getDonnees(), DeclarationDataBean.class);
        return declarationDataBean;
    }

    public void onActionFromSkipAction(long idAction) {
        Action actionToSkip = actionService.findById(idAction);
        if (actionToSkip == null)
            return;
        logger.info("Skipping : action#" + idAction + " state: " + actionToSkip.getEtat() + " => SKIPPED");
        actionService.updateActionState(actionToSkip, Actionstate.SKIPPED.toString());
    }

    public boolean actionIsDoneOrSkipped(Action action) {
        return (action != null && (StringUtils.equalsIgnoreCase(action.getEtat(), Actionstate.DONE.toString()) ||
                StringUtils.equalsIgnoreCase(action.getEtat(), Actionstate.SKIPPED.toString())));
    }

    public Format getFormat() {
        try {
            return new SimpleDateFormat(Utils.FORMAT_DATE);
        } catch (Exception ignored) {
        }
        return new SimpleDateFormat();
    }

}
