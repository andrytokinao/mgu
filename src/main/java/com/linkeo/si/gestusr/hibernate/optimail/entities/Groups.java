package com.linkeo.si.gestusr.hibernate.optimail.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Groups", schema = "", catalog = "linkamas")
public class Groups extends GenericEntity implements Serializable {
    private Long idGroups;
    private String description;
    private int type;

    @Override
    @Transient
    public Object getEntityId() {
        return idGroups;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_group")
    public Long getIdGroups() {
        return idGroups;
    }

    public void setIdGroups(Long idGroups) {
        this.idGroups = idGroups;
    }

    @Column(name = "description")
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Column(name = "type")
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
