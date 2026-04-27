package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.security.Timestamp;
import java.time.LocalDateTime;

public class NopaperUsuarioDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;

	private String id;
	private String name;
	private String userName;
	private String document;
	private String status;
	private String legalType;
	private String date;
	private String idCard;
	private String dateIdCard;
	private String password;
	private String phoneNumber;
	private String registration;
	private boolean isPreRegistration;
	private String externalId;	
	private boolean integrateLinksManually;	
	private String userAccountTypeName;
	private String userAccountTypeId;
	private String email;
	private String institutionalEmail;
	private String userStatusId;
	private String idCardIssuer;
	private String origin;
	
	private String primaryUserGroupId;	
	private PrimaryUserGroup primaryUserGroup;
	
	
	
	
	public boolean isUsuarioDTOPreenchido() {
		return ( this.name !=null ||
				this.email != null ||
				this.externalId != null ||
				this.document != null ||
				this.userName != null ||
				this.idCard != null );
	}
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getLegalType() {
		return legalType;
	}
	public void setLegalType(String legalType) {
		this.legalType = legalType;
	}
	public String getIdCard() {
		return idCard;
	}
	public void setIdCard(String idCard) {
		this.idCard = idCard;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getRegistration() {
		return registration;
	}
	public void setRegistration(String registration) {
		this.registration = registration;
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
	public String getUserAccountTypeName() {
		return userAccountTypeName;
	}
	public void setUserAccountTypeName(String userAccountTypeName) {
		this.userAccountTypeName = userAccountTypeName;
	}
	public String getUserAccountTypeId() {
		return userAccountTypeId;
	}
	public void setUserAccountTypeId(String userAccountTypeId) {
		this.userAccountTypeId = userAccountTypeId;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getInstitutionalEmail() {
		return institutionalEmail;
	}
	public void setInstitutionalEmail(String institutionalEmail) {
		this.institutionalEmail = institutionalEmail;
	}
	public String getUserStatusId() {
		return userStatusId;
	}
	public void setUserStatusId(String userStatusId) {
		this.userStatusId = userStatusId;
	}
	public String getPrimaryUserGroupId() {
		return primaryUserGroupId;
	}
	public void setPrimaryUserGroupId(String primaryUserGroupId) {
		this.primaryUserGroupId = primaryUserGroupId;
	}
	public PrimaryUserGroup getPrimaryUserGroup() {
		return primaryUserGroup;
	}
	public void setPrimaryUserGroup(PrimaryUserGroup primaryUserGroup) {
		this.primaryUserGroup = primaryUserGroup;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getDateIdCard() {
		return dateIdCard;
	}
	public void setDateIdCard(String dateIdCard) {
		this.dateIdCard = dateIdCard;
	}
	public String getIdCardIssuer() {
		return idCardIssuer;
	}
	public void setIdCardIssuer(String idCardIssuer) {
		this.idCardIssuer = idCardIssuer;
	}

	public String getOrigin() {
		return origin;
	}

	public void setOrigin(String origin) {
		this.origin = origin;
	}
		
}
