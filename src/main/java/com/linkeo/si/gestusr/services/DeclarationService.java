package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;

import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */
public interface DeclarationService {

    public void addDeclaration(Declaration d);
    public void updateDeclaration(Declaration d);
    public List<Declaration> getTraitedDeclarationsOfLastMonth();
    public List<Declaration> getStandByDeclarations();
    public List<Declaration> getInProgressDeclarations();
    public List<Declaration> getReadyForValidationDeclarations();
    public Declaration findDeclarationById(Long id);


}
