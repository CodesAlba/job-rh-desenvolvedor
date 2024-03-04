package br.gov.ba.alba.dto;

import java.io.Serializable;

public class PublicoDto implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private String publico;
	

	public String getPublico() {
		return publico;
	}

	public void setPublico(String publico) {
		this.publico = publico;
	}	

}
