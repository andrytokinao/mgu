package com.linkeo.si.gestusr.hibernate.zimbra.entities;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import lombok.Setter;

import javax.persistence.*;


@Entity
@Table(name = "zm_transport", schema = "", catalog = "linkamas")
public class ZimbraTransport extends GenericEntity{
    String email;
    String transport;

    @Override
    @Transient
    public Object getEntityId() {
        return null;
    }

    @Id
    @Column(name="email")
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Column(name="transport")
    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public ZimbraTransport(){

    }

}
