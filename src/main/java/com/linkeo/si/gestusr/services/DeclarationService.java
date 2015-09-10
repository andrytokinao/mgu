package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;

import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */
public interface DeclarationService {

    public void addDeclaration(Declaration d);

    public void updateDeclaration(Declaration d);

    public List<Declaration> getTraitedDeclarationsCreateOfLastMonth();

    public List<Declaration> getStandByDeclarationsCreate();

    public List<Declaration> getInProgressDeclarationsCreate();

    public List<Declaration> getReadyForValidationDeclarationsCreate();

    public Declaration findDeclarationByIdCreate(Long id);

    public Declaration findDeclarationByUid(String uid);

    public void clear();

    public  List<Declaration> getTraitedDeclarationsCreateOfLastMonth(String userID);

    public List<Declaration> getInProgressDeclarationsCreate(String userID);

    public  List<Declaration> getReadyForValidationDeclarationsCreate(String userID);
}
