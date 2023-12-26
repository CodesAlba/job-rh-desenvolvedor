package br.gov.ba.alba.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

public interface ControlRead {
	
	public boolean continuarLeitura(int pagina);
	public boolean configurarLeitura(String usuario, String senha, String url, String urlLotacao, String metodo, String... parmetros) throws JsonMappingException, JsonProcessingException;

	public int obterPaginaCorrente();
	
	public int obterProximaPagina();
	
	public int obterTotalPaginas();
	
	public void obterPaginaInicial(int pagina);
	
	public void refreshConfig() throws JsonMappingException, JsonProcessingException;
	
	public int incrementarContadorPaginas();
	
	public int zerarContadorPaginas();
	
}
