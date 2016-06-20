package com.linkeo.si.gestusr.services.quartz;


import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.TypeDeclaration;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * Created by tvillard on 14/09/2015.
 */
public class ExecuteModifyStateAction extends AbstractExecuteJob {

    @Override
    protected List<Declaration> getDeclarationsEnCours(DeclarationService declarationService, JobExecutionContext context) {
        List<Declaration> declarations = declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS);
        List<Declaration> declarationsEnCours = new ArrayList<>();
        for (Declaration declaration : declarations) {
            JSONObject jsonObject = JSONObject.fromObject(declaration.getDonnees());
            String leavingDate = jsonObject.get(GestusrConstants.declarationDataBeanDateLeavingLinkeo).toString();
            if (StringUtils.isNotBlank(leavingDate) && !StringUtils.equalsIgnoreCase(leavingDate, "null")) {
                Date dateDepartLinkeo = null;
                // try to parse only date part
                if (StringUtils.equals(StringUtils.mid(StringUtils.left(leavingDate, 10), 4, 1), "-")) {
                    dateDepartLinkeo = DateUtils.parseDate(StringUtils.left(leavingDate, 10), "yyyy-MM-dd");
                    if (dateDepartLinkeo != null) {
                        log.debug("[Declaration#" + declaration.getId() + "] dateDepartLinkeo:" + DateUtils.formatDate(dateDepartLinkeo) + " (parsed from '" + StringUtils.left(leavingDate, 10) + "')");
                    }
                }
                if (dateDepartLinkeo == null) {
                    dateDepartLinkeo = DateUtils.parseDate(leavingDate, "yyyy-MM-dd'T'HH:mm:ssz");
                    if (dateDepartLinkeo == null) {
                        // it seems that the date is not formatted properly. Let's try with predefined formats...
                        dateDepartLinkeo = DateUtils.parseDate(leavingDate);
                    }
                    if (dateDepartLinkeo != null) {
                        log.debug("[Declaration#" + declaration.getId() + "] dateDepartLinkeo:" + DateUtils.formatDate(dateDepartLinkeo) + " (parsed from '" + leavingDate + "')");
                    }
                }
                if (dateDepartLinkeo != null) {
                    Date now = new Date();
                    if (dateDepartLinkeo.before(now)) {
                        log.debug("[Declaration#" + declaration.getId() + "] is up to update or depart");
                        declarationsEnCours.add(declaration);
                    }
                }
            } else {
                log.debug("[Declaration#" + declaration.getId() + "] is up to update or depart");
                declarationsEnCours.add(declaration);
            }
        }

        return declarationsEnCours;
    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        log.debug("begin execution User Modification Job quartz");
        super.executeInternal(context);
    }
}


