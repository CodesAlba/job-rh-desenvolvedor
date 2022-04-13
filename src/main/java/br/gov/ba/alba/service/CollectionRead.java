package br.gov.ba.alba.service;

import java.util.List;

public interface CollectionRead<T> {
	
	public 	List<T> readCollection(int pagina);	

	
}
