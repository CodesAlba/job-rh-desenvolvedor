package br.gov.ba.alba.service;

import java.net.SocketException;
import java.util.List;

import org.springframework.web.client.HttpServerErrorException;

public interface CollectionRead<T> {
	
	public 	List<T> readCollection(int pagina) throws HttpServerErrorException, SocketException;
	public void recover(HttpServerErrorException e);
	public boolean configurarParadadoJob();	

	
}
