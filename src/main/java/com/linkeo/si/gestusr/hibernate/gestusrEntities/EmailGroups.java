package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;

@Entity
@Table(name = "email_groups")
public class EmailGroups extends GenericEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_email_groups")
    @NonVisual
    private Long idEmailGroups;

    @Basic
    @Column(name = "id_job")
    private Integer idJob;

    @Basic
    @Column(name = "id_bureau")
    private Integer idBureau;

    @Basic
    @Column(name = "id_zone")
    private Integer idZone;

    @Basic
    @Column(name = "email_groups_ids")
    private String emailGroupsIds;

    @Override
    public Object getEntityId() {
        return null;
    }

    public Long getIdEmailGroups() {
        return idEmailGroups;
    }

    public void setIdEmailGroups(Long idEmailGroups) {
        this.idEmailGroups = idEmailGroups;
    }

    public Integer getIdJob() {
        return idJob;
    }

    public void setIdJob(Integer idJob) {
        this.idJob = idJob;
    }

    public Integer getIdBureau() {
        return idBureau;
    }

    public void setIdBureau(Integer idBureau) {
        this.idBureau = idBureau;
    }

    public String getEmailGroupsIds() {
        return emailGroupsIds;
    }

    public void setEmailGroupsIds(String emailGroupsIds) {
        this.emailGroupsIds = emailGroupsIds;
    }

    public Integer getIdZone() {
        return idZone;
    }

    public void setIdZone(Integer idZone) {
        this.idZone = idZone;
    }
}
