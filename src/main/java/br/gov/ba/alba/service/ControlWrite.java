package br.gov.ba.alba.service;

public interface ControlWrite {
	
	public boolean configurarGravacao(String usuario, String senha, String url, String metodo, String... parmetros);

}
