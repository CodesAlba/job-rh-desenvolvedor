package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.Objects;

public class UserAccountGroups implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String groupId;	
	private Boolean isPrimary;	
	private boolean isResponsibleGroup;	
	private boolean isMainResponsibleGroup;
	private String positionId;	
	private String status;
	private String accountId;
	
	
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public Boolean getIsPrimary() {
		return isPrimary;
	}
	public void setIsPrimary(Boolean isPrimary) {
		this.isPrimary = isPrimary;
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
	public String getPositionId() {
		return positionId;
	}
	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getAccountId() {
		return accountId;
	}
	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}
	
	

}
