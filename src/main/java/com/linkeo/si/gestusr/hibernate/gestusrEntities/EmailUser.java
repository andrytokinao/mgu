package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;

@Entity
@Table(name = "email_user")
public class EmailUser extends GenericEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_email_user")
    @NonVisual
    private Long id;

    @Column(name = "mail")
    private String mail;

    @Column(name = "login")
    private String login;

    @Column(name = "etat")
    private Integer etat;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMails() {
        return mail;
    }

    public void setMails(String mails) {
        this.mail = mails;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public Integer getEtat() {
        return etat;
    }

    public void setEtat(Integer etat) {
        this.etat = etat;
    }

    @Override
    public Object getEntityId() {
        return id;
    }

    public EmailUser(String mail, String login, Integer etat) {
        this.mail = mail;
        this.login = login;
        this.etat = etat;
    }

    public EmailUser() {
    }
}
