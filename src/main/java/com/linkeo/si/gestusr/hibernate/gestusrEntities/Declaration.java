package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;
import java.util.Date;

/**
 * Created by wfarhat on 11/05/2015.
 */
@Entity
@Table(name = "declaration")
public class Declaration extends GenericEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "Id")
    @NonVisual
    private Long id;

    @Column(name = "Date_creation")
    private Date dateCreation;
    @Column(name = "Uid_user")
    private String uidUser;
    @Column(name = "Uid_createur")
    private String uidCreateur;
    @Column(name = "Date_traitement")
    private Date dateTraitement;
    @Column(name = "Etat")
    private String state;
    @Column(name = "Donnees")
    private String donnees;
    @Column(name = "Ticket_Key")
    private String jiraTicket;

    @Column(name = "Type")
    private String type;


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setUidUser(String uidUser) {
        this.uidUser = uidUser;
    }

    public String getUidUser() {
        return uidUser;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setJiraTicket(String jiraTicket) {
        this.jiraTicket = jiraTicket;
    }

    public void setDonnees(String donnees) {
        this.donnees = donnees;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setDateTraitement(Date dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public void setUidCreateur(String uidCreateur) {
        this.uidCreateur = uidCreateur;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getJiraTicket() {
        return jiraTicket;
    }

    public String getDonnees() {
        return donnees;
    }

    public String getState() {
        return state;
    }

    public Date getDateTraitement() {
        return dateTraitement;
    }

    public String getUidCreateur() {
        return uidCreateur;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public Long getId() {
        return id;
    }

    @Override
    public Object getEntityId() {
        return id;
    }
}
