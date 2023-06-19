package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;
import java.util.Date;

/**
 * Created by wfarhat on 11/05/2015.
 * updated by Gino on 16/06/2023
 */
@Entity
@Table(name = "declaration")
@Data
@NoArgsConstructor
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

//    public String getType() {
//        return type;
//    }

//    public void setType(String type) {
//        this.type = type;
//    }

//    public String getUidUser() {
//        return uidUser;
//    }
//
//    public void setUidUser(String uidUser) {
//        this.uidUser = uidUser;
//    }

//    public String getJiraTicket() {
//        return jiraTicket;
//    }
//
//    public void setJiraTicket(String jiraTicket) {
//        this.jiraTicket = jiraTicket;
//    }

//    public String getDonnees() {
//        return donnees;
//    }
//
//    public void setDonnees(String donnees) {
//        this.donnees = donnees;
//    }

//    public String getState() {
//        return state;
//    }
//
//    public void setState(String state) {
//        this.state = state;
//    }

//    public Date getDateTraitement() {
//        return dateTraitement;
//    }
//
//    public void setDateTraitement(Date dateTraitement) {
//        this.dateTraitement = dateTraitement;
//    }

//    public String getUidCreateur() {
//        return uidCreateur;
//    }
//
//    public void setUidCreateur(String uidCreateur) {
//        this.uidCreateur = uidCreateur;
//    }

//    public Date getDateCreation() {
//        return dateCreation;
//    }
//
//    public void setDateCreation(Date dateCreation) {
//        this.dateCreation = dateCreation;
//    }

//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }

    @Override
    public Object getEntityId() {
        return id;
    }

    @Override
    public String toString() {
        return "Declaration{" +
                "id=" + id +
                ", dateCreation=" + dateCreation +
                ", uidUser='" + uidUser + '\'' +
                ", uidCreateur='" + uidCreateur + '\'' +
                ", dateTraitement=" + dateTraitement +
                ", state='" + state + '\'' +
                ", donnees='" + donnees + '\'' +
                ", jiraTicket='" + jiraTicket + '\'' +
                ", type='" + type + '\'' +
                '}';
    }


    public Declaration(Declaration declaration) {
        this.setId(declaration.getId());
        this.setUidUser(declaration.getUidUser());
        this.setUidCreateur(declaration.getUidCreateur());
        this.setType(declaration.getType());
        this.setState(declaration.getState());
        this.setDateTraitement(declaration.getDateTraitement());
        this.setDonnees(declaration.getDonnees());
        this.setJiraTicket(declaration.getJiraTicket());
    }

}
