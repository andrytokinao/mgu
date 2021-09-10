package com.linkeo.si.gestusr.hibernate.optimail.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "User_Group", schema = "", catalog = "linkamas")
public class UserGroup extends GenericEntity implements Serializable {
    private Integer idUser;
    private Integer idGroup;

    @Override
    @Transient
    public Object getEntityId() {
        return null;
    }

    @Id
    @Column(name = "id_user")
    public Integer getIdUser() {
        return idUser;
    }

    public void setIdUser(Integer idUser) {
        this.idUser = idUser;
    }

    @Column(name = "id_group")
    public Integer getIdGroup() {
        return idGroup;
    }

    public void setIdGroup(Integer idGroup) {
        this.idGroup = idGroup;
    }

    public UserGroup(Integer idUser, Integer idGroup) {
        this.idUser = idUser;
        this.idGroup = idGroup;
    }

    public UserGroup() {
    }

}