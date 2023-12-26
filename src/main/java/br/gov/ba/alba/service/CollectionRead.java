package br.gov.ba.alba.service;

import java.net.SocketException;
import java.util.List;

import org.springframework.context.NoSuchMessageException;
import org.springframework.web.client.HttpServerErrorException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

public interface CollectionRead<T> {
	
	public 	List<T> readCollection(int pagina) throws HttpServerErrorException, SocketException, NoSuchMessageException, JsonMappingException, JsonProcessingException;
	
	public void recover(HttpServerErrorException e);
	
	public boolean configurarParadadoJob();	

	
}
