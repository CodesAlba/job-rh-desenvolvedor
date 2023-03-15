package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class ValueGrupo  implements Serializable{
	
	private Integer totalItems;

	private List<ItemsGrupo> items;
	
	

	public Integer getTotalItems() {
		return totalItems;
	}
	public void setTotalItems(Integer totalItems) {
		this.totalItems = totalItems;
	}

	public List<ItemsGrupo> getItems() {
		return items;
	}

	public void setItems(List<ItemsGrupo> items) {
		this.items = items;
	}

}
