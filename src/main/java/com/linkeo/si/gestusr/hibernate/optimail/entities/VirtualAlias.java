package com.linkeo.si.gestusr.hibernate.optimail.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Virtual_alias", schema = "", catalog = "linkamas")
public class VirtualAlias extends GenericEntity implements Serializable {
    private Long idUser;
    private String address;
    private String goTo;

    @Column(name = "id_user")
    public Long getIdUser() {
        return idUser;
    }

    public void setIdUser(Long idUser) {
        this.idUser = idUser;
    }

    @Id
    @Column(name = "address")
    public String getAddress() {
        return address;
    }

    public void setAddress(String adress) {
        this.address = adress;
    }

    @Column(name = "goto")
    public String getGoTo() {
        return goTo;
    }

    public void setGoTo(String goTo) {
        this.goTo = goTo;
    }

    @Override
    @Transient
    public Object getEntityId() {
        return idUser;
    }

    public VirtualAlias() {
    }

    public VirtualAlias(String address, String goTo, Long idUser) {
        this.setAddress(address);
        this.setGoTo(goTo);
        this.setIdUser(idUser);
    }
}
