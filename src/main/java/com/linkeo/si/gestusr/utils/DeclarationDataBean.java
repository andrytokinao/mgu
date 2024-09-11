package com.linkeo.si.gestusr.utils;

import java.util.Date;

/**
 * Created by wfarhat on 11/05/2015.
 */
public class DeclarationDataBean implements Cloneable {
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    private String firstName;
    private String lastName;
    private String address;
    private String zip;
    private String city;
    private String personalMail;
    private String personalTel;
    private Date dateBeginLinkeo;
    private Date weekOfRdv;
    private Date singleLaunch;
    private String zone;
    private String bureau;
    private String departement;
    private Date dateOfarrivalParisTraining;
    private String telLinkeo;
    private String job;
    private String oldJob;
    private String idCDS;
    private Date dateLeavingLinkeo;
    private String password;
    private String description;
    private String linkeoMail;
    private String uidResponsableOrRemplacant;
    private String login;
    private String uid;
    private String pays;
    private Boolean mailRedirection;
    private String uidNumber;

    public Date getDateLeavingLinkeo() {
        return dateLeavingLinkeo;
    }

    public void setDateLeavingLinkeo(Date dateLeavingLinkeo) {
        this.dateLeavingLinkeo = dateLeavingLinkeo;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        //Premiere lettre en Maj
        if (firstName != null && firstName.length() > 1) {
            this.firstName = firstName.substring(0, 1).toUpperCase() + firstName.substring(1).toLowerCase();
        }
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName.toUpperCase();
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getZip() {
        return zip;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPersonalMail() {
        return personalMail;
    }

    public void setPersonalMail(String personalMail) {
        this.personalMail = personalMail;
    }

    public String getPersonalTel() {
        return personalTel;
    }

    public void setPersonalTel(String personalTel) {
        this.personalTel = personalTel;
    }

    public Date getDateBeginLinkeo() {
        return dateBeginLinkeo;
    }

    public void setDateBeginLinkeo(Date dateBeginLinkeo) {
        this.dateBeginLinkeo = dateBeginLinkeo;
    }

    public Date getWeekOfRdv() {
        return weekOfRdv;
    }

    public void setWeekOfRdv(Date weekOfRdv) {
        this.weekOfRdv = weekOfRdv;
    }

    public Date getSingleLaunch() {
        return singleLaunch;
    }

    public void setSingleLaunch(Date singleLaunch) {
        this.singleLaunch = singleLaunch;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        this.departement = departement;
    }

    public Date getDateOfarrivalParisTraining() {
        return dateOfarrivalParisTraining;
    }

    public void setDateOfarrivalParisTraining(Date dateOfarrivalParisTraining) {
        this.dateOfarrivalParisTraining = dateOfarrivalParisTraining;
    }

    public String getTelLinkeo() {
        return telLinkeo;
    }

    public void setTelLinkeo(String telLinkeo) {
        this.telLinkeo = telLinkeo;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getOldJob() {
        return oldJob;
    }

    public void setOldJob(String oldJob) {
        this.oldJob = oldJob;
    }

    public String getIdCDS() {
        return idCDS;
    }

    public void setIdCDS(String idCDS) {
        this.idCDS = idCDS;
    }

    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLinkeoMail() {
        return linkeoMail;
    }

    public void setLinkeoMail(String linkeoMail) {
        this.linkeoMail = linkeoMail;
    }

    public String getUidResponsableOrRemplacant() {
        return uidResponsableOrRemplacant;
    }

    public void setUidResponsableOrRemplacant(String uidResponsableOrRemplacant) {
        this.uidResponsableOrRemplacant = uidResponsableOrRemplacant;
    }

    public String getBureau() {
        return bureau;
    }

    public void setBureau(final String bureau) {
        this.bureau = bureau;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getUidNumber() {
        return uidNumber;
    }

    public void setUidNumber(String uidNumber) {
        this.uidNumber = uidNumber;
    }

    @Override
    public String toString() {
        return "DeclarationDataBean{" +
                "id=" + id +
                ", uidNumber='" + uidNumber + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", address='" + address + '\'' +
                ", zip='" + zip + '\'' +
                ", city='" + city + '\'' +
                ", personalMail='" + personalMail + '\'' +
                ", personalTel='" + personalTel + '\'' +
                ", dateBeginLinkeo=" + dateBeginLinkeo +
                ", weekOfRdv=" + weekOfRdv +
                ", singleLaunch=" + singleLaunch +
                ", zone='" + zone + '\'' +
                ", bureau='" + bureau + '\'' +
                ", departement='" + departement + '\'' +
                ", dateOfarrivalParisTraining=" + dateOfarrivalParisTraining +
                ", telLinkeo='" + telLinkeo + '\'' +
                ", job='" + job + '\'' +
                ", oldJob='" + oldJob + '\'' +
                ", idCDS='" + idCDS + '\'' +
                ", dateLeavingLinkeo=" + dateLeavingLinkeo +
                ", password='" + password + '\'' +
                ", description='" + description + '\'' +
                ", linkeoMail='" + linkeoMail + '\'' +
                ", uidResponsableOrRemplacant='" + uidResponsableOrRemplacant + '\'' +
                ", login='" + login + '\'' +
                ", uid='" + uid + '\'' +
                ", pays='" + pays + '\'' +
                '}';
    }

    public Boolean getMailRedirection() {
        return mailRedirection;
    }

    public void setMailRedirection(Boolean mailRedirection) {
        this.mailRedirection = mailRedirection;
    }
}


