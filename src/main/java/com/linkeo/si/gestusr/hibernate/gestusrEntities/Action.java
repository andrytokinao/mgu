package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;
import java.util.Date;

/**
 * Created by wfarhat on 06/05/2015.
 */

@Entity
@Table(name = "action")
public class Action extends GenericEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "Id")
    @NonVisual
    private Long id;

    @Column(name = "Type")
    private String type;

    @Column(name = "Etat")
    private String etat;

    @Column(name = "Priorite")
    private int priorite;

    @Column(name = "Donnees")
    private String donnees;

    @Column(name = "Reference")
    private String reference;

    @Column(name = "Message")
    private String message;

    @Column(name = "Date_traitement")
    private Date dateTraitement;

    @Column(name = "Date_debut")
    private Date dateDebut;

    @Column(name = "Id_declaration")
    private Long idDeclaration;

    @Override
    public Object getEntityId() {
        return id;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getReference() {
        return reference;
    }

    public String getDonnees() {
        return donnees;
    }

    public int getPriorite() {
        return priorite;
    }

    public String getEtat() {
        return etat;
    }

    public String getType() {
        return type;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public void setDonnees(String donnees) {
        this.donnees = donnees;
    }

    public void setPriorite(int priorite) {
        this.priorite = priorite;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getIdDeclaration() {
        return idDeclaration;
    }

    public void setIdDeclaration(Long idDeclaration) {
        this.idDeclaration = idDeclaration;
    }

    public Date getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(Date dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }
}
