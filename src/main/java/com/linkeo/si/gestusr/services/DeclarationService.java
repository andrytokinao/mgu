package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.DeclarationState;
import com.linkeo.si.gestusr.utils.TypeDeclaration;

import java.util.Date;
import java.util.List;

/**
 * Created by wfarhat on 11/05/2015.
 */
public interface DeclarationService {

    public void clear();

    public void addDeclaration(Declaration d);

    public void updateDeclaration(Declaration d);

    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state);

    List<Declaration> getDeclarationsOfLastMonth(TypeDeclaration type, DeclarationState state);

    public List<Declaration> getDeclarations(TypeDeclaration type, DeclarationState state, String userID, Date date);

    public Declaration findDeclarationByIdCreate(Long id);

    public Declaration findDeclarationByUid(String uid);

    public List<Declaration> getDeclarationsOfLastMonth(TypeDeclaration create, DeclarationState traitee, String userID);
}
