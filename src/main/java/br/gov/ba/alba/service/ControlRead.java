package br.gov.ba.alba.service;

public interface ControlRead {
	
	public boolean continuarLeitura(int pagina);
	public boolean configurarLeitura(String usuario, String senha, String url, String urlLotacao, String metodo, String... parmetros);

	public int obterPaginaCorrente();
	
	public int obterProximaPagina();
	
	public int obterTotalPaginas();
	
	public void obterPaginaInicial(int pagina);
	
	public void refreshConfig();
	
	public int incrementarContadorPaginas();
	
	public int zerarContadorPaginas();
	
}
