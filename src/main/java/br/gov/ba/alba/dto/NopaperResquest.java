package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class NopaperResquest  implements Serializable{
	
	private Value value;

	public Value getValue() {
		return value;
	}

	public void setValue(Value value) {
		this.value = value;
	}	

}
