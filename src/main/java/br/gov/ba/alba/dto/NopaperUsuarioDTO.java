package br.gov.ba.alba.dto;

import java.io.Serializable;

public class NopaperUsuarioDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String legalType;
	
	private String name;
	private String userName;
	private String document;
	private String status;
	private String institutionalEmail;
	private boolean isPreRegistration;
	private String externalId;	
	private boolean integrateLinksManually;	
	private PrimaryUserGroup primaryUserGroup;
	
	public String getLegalType() {
		return legalType;
	}
	public void setLegalType(String legalType) {
		this.legalType = legalType;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getDocument() {
		return document;
	}
	public void setDocument(String document) {
		this.document = document;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getInstitutionalEmail() {
		return institutionalEmail;
	}
	public void setInstitutionalEmail(String institutionalEmail) {
		this.institutionalEmail = institutionalEmail;
	}
	public boolean isPreRegistration() {
		return isPreRegistration;
	}
	public void setPreRegistration(boolean isPreRegistration) {
		this.isPreRegistration = isPreRegistration;
	}
	public String getExternalId() {
		return externalId;
	}
	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}
	public boolean isIntegrateLinksManually() {
		return integrateLinksManually;
	}
	public void setIntegrateLinksManually(boolean integrateLinksManually) {
		this.integrateLinksManually = integrateLinksManually;
	}
	public PrimaryUserGroup getPrimaryUserGroup() {
		return primaryUserGroup;
	}
	public void setPrimaryUserGroup(PrimaryUserGroup primaryUserGroup) {
		this.primaryUserGroup = primaryUserGroup;
	}

}
