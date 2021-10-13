package com.linkeo.si.gestusr.hibernate.optimail.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "User", schema = "", catalog = "linkamas")
public class User extends GenericEntity implements Serializable {
    private Long idUser;
    private String login;
    private String password;
    private String nom;
    private String prenom;
    private String name;
    private Integer quotaBytes;
    private Integer onvacation;
    private String vacationText;
    private String address;

    @Override
    @Transient
    public Object getEntityId() {
        return idUser;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_user")
    public Long getIdUser() {
        return idUser;
    }

    public void setIdUser(Long idUser) {
        this.idUser = idUser;
    }

    @Column(name = "login")
    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    @Column(name = "password")
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Column(name = "nom")
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    @Column(name = "prenom")
    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "quota_bytes")
    public Integer getQuotaBytes() {
        return quotaBytes;
    }

    public void setQuotaBytes(Integer quotaBytes) {
        this.quotaBytes = quotaBytes;
    }

    @Column(name = "onvacation")
    public Integer getOnvacation() {
        return onvacation;
    }

    public void setOnvacation(Integer onvacation) {
        this.onvacation = onvacation;
    }

    @Column(name = "address")
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Column(name = "vacation_text")
    public String getVacationText() {
        return vacationText;
    }

    public void setVacationText(String vacationText) {
        this.vacationText = vacationText;
    }
}
