package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class NopaperResquest  implements Serializable{
	
	private Value data;
	
	private Boolean successed;

	public Value getData() {
		return data;
	}
	public void setData(Value data) {
		this.data = data;
	}
	public Boolean getSuccessed() {
		return successed;
	}
	public void setSuccessed(Boolean successed) {
		this.successed = successed;
	}
	
	
}
