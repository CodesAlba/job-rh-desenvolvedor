package br.gov.ba.alba.service;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

public interface CollectionReadLotacao<T> {
	
	public 	List<T> readCollectionLotacao(int pagina) throws JsonMappingException, JsonProcessingException;	

	
}