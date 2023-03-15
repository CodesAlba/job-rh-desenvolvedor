package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class ValueCargo  implements Serializable{
	
	private Integer totalItems;

	private List<ItemsCargo> items;
	
	

	public Integer getTotalItems() {
		return totalItems;
	}
	public void setTotalItems(Integer totalItems) {
		this.totalItems = totalItems;
	}
	public List<ItemsCargo> getItems() {
		return items;
	}
	public void setItems(List<ItemsCargo> items) {
		this.items = items;
	}

}
