package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class Value  implements Serializable{
	
	private Integer totalItems;

	private List<Items> items;
	
	

	public Integer getTotalItems() {
		return totalItems;
	}
	public void setTotalItems(Integer totalItems) {
		this.totalItems = totalItems;
	}

	public List<Items> getItems() {
		return items;
	}

	public void setItems(List<Items> items) {
		this.items = items;
	}


	


}
