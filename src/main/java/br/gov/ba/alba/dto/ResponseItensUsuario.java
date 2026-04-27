package br.gov.ba.alba.dto;

import java.io.Serializable;

public class ResponseItensUsuario implements Serializable {

	private static final long serialVersionUID = 1L;

	private ItensUsuario data;
	private boolean successed;
	private boolean failure;
	
	

	public ItensUsuario getData() {
		return data;
	}

	public void setData(ItensUsuario data) {
		this.data = data;
	}

	public boolean isSuccessed() {
		return successed;
	}

	public void setSuccessed(boolean successed) {
		this.successed = successed;
	}

	public boolean isFailure() {
		return failure;
	}

	public void setFailure(boolean failure) {
		this.failure = failure;
	}

}
