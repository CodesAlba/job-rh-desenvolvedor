package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.Objects;

public class NopaperUsuarioDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String name;
	private String userName;
	private String document;
	private String status;
	private boolean isPreRegistration;
	private String externalId;	
	private boolean integrateLinksManually;	
	private String userAccountTypeName;
	private String userAccountTypeId;
	private String email;
	private String password;
	private String userStatusId;	
	private boolean isResponsibleGroup;	
	private boolean isMainResponsibleGroup;
	private boolean isPrimary;	
	private String positionId;	
	private String groupId;		
	
	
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
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getUserStatusId() {
		return userStatusId;
	}
	public void setUserStatusId(String userStatusId) {
		this.userStatusId = userStatusId;
	}
	public boolean isResponsibleGroup() {
		return isResponsibleGroup;
	}
	public void setResponsibleGroup(boolean isResponsibleGroup) {
		this.isResponsibleGroup = isResponsibleGroup;
	}
	public boolean isMainResponsibleGroup() {
		return isMainResponsibleGroup;
	}
	public void setMainResponsibleGroup(boolean isMainResponsibleGroup) {
		this.isMainResponsibleGroup = isMainResponsibleGroup;
	}
	public boolean isPrimary() {
		return isPrimary;
	}
	public void setPrimary(boolean isPrimary) {
		this.isPrimary = isPrimary;
	}
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	@Override
	public int hashCode() {
		return Objects.hash(externalId);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		NopaperUsuarioDTO other = (NopaperUsuarioDTO) obj;
		return Objects.equals(externalId, other.externalId);
	}
	





}
