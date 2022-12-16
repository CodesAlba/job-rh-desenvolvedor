package br.gov.ba.alba.dto;

import java.io.Serializable;

public class TipoCargoDTO implements Serializable{

	private String name;
	private String description;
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
	public String getExternalId() {
		return externalId;
	}
	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}
	
	
	
}
