package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class NopaperResquestPost  implements Serializable{
	
	private List<Items> items;

	public List<Items> getItems() {
		return items;
	}

	public void setItems(List<Items> items) {
		this.items = items;
	}

	

}
