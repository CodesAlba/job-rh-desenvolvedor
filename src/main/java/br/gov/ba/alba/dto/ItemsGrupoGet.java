package br.gov.ba.alba.dto;

import java.io.Serializable;

public class ItemsGrupoGet implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private String id;	
	private String externalId;	
	private String name;
	private String description;
	private String typeId;
	private String typeName;
	private Integer order;
	private String acronym;
	private String temporality;
	private String status;
	
	public String getExternalId() {
		return externalId;
	}
	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}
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
	public String getTypeId() {
		return typeId;
	}
	public void setTypeId(String typeId) {
		this.typeId = typeId;
	}
	public String getTypeName() {
		return typeName;
	}
	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}
	public Integer getOrder() {
		return order;
	}
	public void setOrder(Integer order) {
		this.order = order;
	}
	public String getAcronym() {
		return acronym;
	}
	public void setAcronym(String acronym) {
		this.acronym = acronym;
	}
	public String getTemporality() {
		return temporality;
	}
	public void setTemporality(String temporality) {
		this.temporality = temporality;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	
	
	

	
	
	

}
