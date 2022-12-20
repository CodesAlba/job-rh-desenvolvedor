package br.gov.ba.alba.dto;

import java.io.Serializable;

public class PrimaryUserGroup implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private String externalId;	
	private boolean isResponsibleGroup;	
	private boolean isMainResponsibleGroup;
	private boolean isPrimary;	
	private String positionId;	
	private String groupId;		
	private String status;
	
	public String getExternalId() {
		return externalId;
	}
	public void setExternalId(String externalId) {
		this.externalId = externalId;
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((externalId == null) ? 0 : externalId.hashCode());
		return result;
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
		if (externalId == null) {
			if (other.externalId != null)
				return false;
		} else if (!externalId.equals(other.externalId))
			return false;
		return true;
	}	

}
