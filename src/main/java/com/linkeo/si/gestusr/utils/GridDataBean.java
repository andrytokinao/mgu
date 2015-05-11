package com.linkeo.si.gestusr.utils;

import java.util.Date;

public class GridDataBean {
	private Long idDeclaration;
	private String uidCreateur;
	private String nameCreateur;
	private String nameUser;
	private Date dateCreation;
	private Date dateTraitement; 
	public String getTicketKey() {
		return ticketKey;
	}
	public void setTicketKey(String ticketKey) {
		this.ticketKey = ticketKey;
	}
	private String ticketKey;
	
	public Long getIdDeclaration() {
		return idDeclaration;
	}
	public void setIdDeclaration(Long idDeclaration) {
		this.idDeclaration = idDeclaration;
	}
	public String getUidCreateur() {
		return uidCreateur;
	}
	public void setUidCreateur(String uidCreateur) {
		this.uidCreateur = uidCreateur;
	}
	public String getNameCreateur() {
		return nameCreateur;
	}
	public void setNameCreateur(String nameCreateur) {
		this.nameCreateur = nameCreateur;
	}
	public String getNameUser() {
		return nameUser;
	}
	public void setNameUser(String nameUser) {
		this.nameUser = nameUser;
	}
	public Date getDateCreation() {
		return dateCreation;
	}
	public void setDateCreation(Date dateCreation) {
		this.dateCreation = dateCreation;
	}
	public Date getDateTraitement() {
		return dateTraitement;
	}
	public void setDateTraitement(Date dateTraitement) {
		this.dateTraitement = dateTraitement;
	}
	
}
