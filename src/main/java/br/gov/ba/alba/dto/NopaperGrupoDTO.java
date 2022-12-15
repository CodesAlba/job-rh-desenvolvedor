package br.gov.ba.alba.dto;

import java.time.LocalDateTime;

public class NopaperGrupoDTO {
	
	private String name;
	private String description;
	private String acronym;
	private String acronymGroup;
	private String email;
	private String phoneNumber;
	private String temporality;
	private String ownerId;
	private String responsibleId;
	private String parentId;
	private String addressId;
	private String typeId;
	private LocalDateTime beginDate;
	private LocalDateTime endDate;
	private String externalId;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getAcronym() {
		return acronym;
	}
	public void setAcronym(String acronym) {
		this.acronym = acronym;
	}
	public String getAcronymGroup() {
		return acronymGroup;
	}
	public void setAcronymGroup(String acronymGroup) {
		this.acronymGroup = acronymGroup;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getTemporality() {
		return temporality;
	}
	public void setTemporality(String temporality) {
		this.temporality = temporality;
	}
	public String getOwnerId() {
		return ownerId;
	}
	public void setOwnerId(String ownerId) {
		this.ownerId = ownerId;
	}
	public String getResponsibleId() {
		return responsibleId;
	}
	public void setResponsibleId(String responsibleId) {
		this.responsibleId = responsibleId;
	}
	public String getParentId() {
		return parentId;
	}
	public void setParentId(String parentId) {
		this.parentId = parentId;
	}
	public String getAddressId() {
		return addressId;
	}
	public void setAddressId(String addressId) {
		this.addressId = addressId;
	}
	public String getTypeId() {
		return typeId;
	}
	public void setTypeId(String typeId) {
		this.typeId = typeId;
	}
	public LocalDateTime getBeginDate() {
		return beginDate;
	}
	public void setBeginDate(LocalDateTime beginDate) {
		this.beginDate = beginDate;
	}
	public LocalDateTime getEndDate() {
		return endDate;
	}
	public void setEndDate(LocalDateTime endDate) {
		this.endDate = endDate;
	}
	public String getExternalId() {
		return externalId;
	}
	public void setExternalId(String externalId) {
		this.externalId = externalId;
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
		NopaperGrupoDTO other = (NopaperGrupoDTO) obj;
		if (externalId == null) {
			if (other.externalId != null)
				return false;
		} else if (!externalId.equals(other.externalId))
			return false;
		return true;
	}
	

}
