package com.linkeo.si.gestusr.hibernate.gestusrEntities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.tapestry5.beaneditor.NonVisual;

import javax.persistence.*;

@Entity
@Table(name = "ldap_members")
public class LdapMembers extends GenericEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_ldap_members")
    @NonVisual
    private Long idLdapMembers;

    @Basic
    @Column(name = "id_job")
    private Long idJob;

    @Basic
    @Column(name = "id_zone")
    private Integer idZone;

    @Basic
    @Column(name = "job_member_ldap")
    private String jobMemberLdap;


    @Override
    public Object getEntityId() {
        return idLdapMembers;
    }

    public Long getIdLdapMembers() {
        return idLdapMembers;
    }

    public void setIdLdapMembers(Long idLdapMembers) {
        this.idLdapMembers = idLdapMembers;
    }

    public Long getIdJob() {
        return idJob;
    }

    public void setIdJob(Long idJob) {
        this.idJob = idJob;
    }

    public Integer getIdZone() {
        return idZone;
    }

    public void setIdZone(Integer idZone) {
        this.idZone = idZone;
    }

    public String getJobMemberLdap() {
        return jobMemberLdap;
    }

    public void setJobMemberLdap(String jobMemberLdap) {
        this.jobMemberLdap = jobMemberLdap;
    }
}
