package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class NopaperResquestPost  implements Serializable{
	
	private List<ItemsCargo> items;

	public List<ItemsCargo> getItems() {
		return items;
	}

	public void setItems(List<ItemsCargo> items) {
		this.items = items;
	}

	

}
