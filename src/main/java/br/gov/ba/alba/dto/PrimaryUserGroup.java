package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.Objects;

public class PrimaryUserGroup implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String groupId;	
	private Boolean isPrimary;	
//	private boolean isResponsibleGroup;	
	private boolean isMainResponsibleGroup;
	private String positionId;	
	private String status;
//	private String externalId;
	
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
//	public boolean isResponsibleGroup() {
//		return isResponsibleGroup;
//	}
//	public void setResponsibleGroup(boolean isResponsibleGroup) {
//		this.isResponsibleGroup = isResponsibleGroup;
//	}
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
//	public String getExternalId() {
//		return externalId;
//	}
//	public void setExternalId(String externalId) {
//		this.externalId = externalId;
//	}
	
	@Override
	public int hashCode() {
		return Objects.hash(groupId);
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		PrimaryUserGroup other = (PrimaryUserGroup) obj;
		return Objects.equals(groupId, other.groupId);
	}

	
	

}
