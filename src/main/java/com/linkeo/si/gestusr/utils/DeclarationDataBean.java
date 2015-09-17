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
    private String firstWeekAccomp;
    private String weekTraining;
    private String secondWeekTraing;
    private String weekOfRdv;
    private String singleLaunch;
    private String zone;
    private String departement;
    private Date dateOfarrivalParisTraing;
    private String hardware;
    private String software;
    private String telLinkeo;
    private String job;
    private String oldJob;
    private String idCDS;
    private Date dateLeavingLinkeo;
    private String password;
    private String description;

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
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getWeekTraining() {
        return weekTraining;
    }

    public void setWeekTraining(String weekTraining) {
        this.weekTraining = weekTraining;
    }

    public String getSecondWeekTraing() {
        return secondWeekTraing;
    }

    public void setSecondWeekTraing(String secondWeekTraing) {
        this.secondWeekTraing = secondWeekTraing;
    }

    public String getFirstWeekAccomp() {
        return firstWeekAccomp;
    }

    public void setFirstWeekAccomp(String firstWeekAccomp) {
        this.firstWeekAccomp = firstWeekAccomp;
    }

    public String getWeekOfRdv() {
        return weekOfRdv;
    }

    public void setWeekOfRdv(String weekOfRdv) {
        this.weekOfRdv = weekOfRdv;
    }

    public String getSingleLaunch() {
        return singleLaunch;
    }

    public void setSingleLaunch(String singleLaunch) {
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

    public Date getDateOfarrivalParisTraing() {
        return dateOfarrivalParisTraing;
    }

    public void setDateOfarrivalParisTraing(Date dateOfarrivalParisTraing) {
        this.dateOfarrivalParisTraing = dateOfarrivalParisTraing;
    }

    public String getHardware() {
        return hardware;
    }

    public void setHardware(String hardware) {
        this.hardware = hardware;
    }

    public String getSoftware() {
        return software;
    }

    public void setSoftware(String software) {
        this.software = software;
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
}


