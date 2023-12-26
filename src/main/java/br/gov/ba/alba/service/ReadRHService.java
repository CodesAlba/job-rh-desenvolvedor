package br.gov.ba.alba.service;

import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.NoSuchMessageException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import br.gov.ba.alba.dto.DadosLotacaoDTO;
import br.gov.ba.alba.dto.DadosServidorDTO;
import br.gov.ba.alba.dto.LotacaoDTO;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.form.AutenticacaoForm;
import br.gov.ba.alba.service.exception.AutenticacaoInvalidaException;
import br.gov.ba.alba.service.exception.MetodoInvalidoException;
import br.gov.ba.alba.service.exception.UrlInvalidaException;



@Service
@EnableRetry
public class ReadRHService   implements ControlRead, CollectionRead<ServidorDTO>, CollectionReadLotacao<LotacaoDTO>   {
	
	@Autowired
	public HttpHeadersService httpHeadersService;
	
	@Value("${app.restservice.base.rh}")
	private String BASE_RH;
	
	@Autowired(required=true)
	private RestTemplate restTemplate;	
	
	private final int PAGINA_INCIAL = 0;
	private Logger log = LoggerFactory.getLogger(ReadRHService.class);
	private String usuario;
	private String senha;	
	private String url;		
	private String urlLotacao;	
	private String metodo;		
	private Integer paginaInicial;
	private int pagina; 	
	private int contadorPaginasDecider;	
	private Integer totalPaginas;
	private boolean retornoConfigurarLeitura;
	private boolean retornoContinuarLeitura;	
	
	private boolean retornoParadaDoJob;	
	
	
	
	@Override
	public boolean configurarLeitura(String usuario, String senha, String url, String urlLotacao, String metodo, String... parmetros) throws JsonMappingException, JsonProcessingException {		
		
		if ( usuario.isEmpty() || senha.isEmpty() ) {
			retornoConfigurarLeitura = false;
			throw new AutenticacaoInvalidaException("Usuario/Senha da autenticação inválido");		
		}
			
		if (url.isEmpty()) {
			retornoConfigurarLeitura = false;
			throw new UrlInvalidaException("URL inválida");
		}		
			
		if (!metodo.contentEquals("POST")) {
			retornoConfigurarLeitura = false;
			throw new MetodoInvalidoException("Método inválido");
		}
		
		this.usuario = usuario;
		this.senha   = senha;
		this.url = url;
		this.urlLotacao = urlLotacao;
		this.metodo = metodo;
		this.paginaInicial = PAGINA_INCIAL;

		calculoTotalPaginas();
		
		retornoParadaDoJob = false;	
		
		this.pagina = 1;
		retornoConfigurarLeitura = true;			
	
		return retornoConfigurarLeitura;		
		
	}
	

	@Override
	public void obterPaginaInicial(int pagina) {	
	    	this.paginaInicial = pagina;   
	}
	

	@Override
	public boolean continuarLeitura(int pagina)  {	
		this.retornoContinuarLeitura = obterPaginaCorrente() <= getTotalPaginas();
		return this.retornoContinuarLeitura; 
	
	}


	@Override
	public int obterTotalPaginas() {		
		return getTotalPaginas();
	}
	
	
	private void calculoTotalPaginas() throws JsonMappingException, JsonProcessingException {

		AutenticacaoForm autenticacaoForm = new AutenticacaoForm();
		autenticacaoForm.setEmail(getUsuario());
		autenticacaoForm.setPassword(getSenha());		
		
        String url = BASE_RH + getUrl() +PAGINA_INCIAL;        
       
		HttpEntity requestEnty = new HttpEntity<>(autenticacaoForm, null);		
	
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}		
		
		String response = restTemplate.exchange(url, HttpMethod.POST, requestEnty, String.class).getBody();

		ObjectMapper objectMapper = new ObjectMapper();
		DadosServidorDTO dadosServidorDTO = objectMapper.readValue(response, DadosServidorDTO.class);
		
		int totalPaginas = dadosServidorDTO.getPaginacao()[PAGINA_INCIAL].getUltima_pagina();		
		setTotalPaginas(totalPaginas);
		
		System.out.println("=======JOB SINCRONIZAÇÂO - TOTAL DE PAGINAS ======> " + totalPaginas);		
	}
	

	@Override
	public void refreshConfig() throws JsonMappingException, JsonProcessingException {
		boolean configurarLeitura = this.configurarLeitura(this.usuario, this.senha, this.url, this.metodo, null);
		if(!configurarLeitura) {
			throw new MetodoInvalidoException("Não foi possível reset nas configurações");
		}
	}		
	
	@Override
	public boolean configurarParadadoJob() {			
		retornoParadaDoJob = true;
		return retornoParadaDoJob;
	}
	
	@Override
	public int obterPaginaCorrente() {
		return getPagina();
	}

	@Override
	public int obterProximaPagina() {
		this.pagina++;
		return this.pagina;
	}
	
	@Override
	public int incrementarContadorPaginas() {
		this.contadorPaginasDecider++;
		return this.contadorPaginasDecider;
	}
	
	@Override
	public int zerarContadorPaginas() {
		contadorPaginasDecider = 0;
		return this.contadorPaginasDecider;
	}
	
	@Override
	@Qualifier( value = "restTemplate")
    @Retryable( value = {HttpServerErrorException.class, SocketException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public List<ServidorDTO> readCollection(int pagina) throws HttpServerErrorException, SocketException, NoSuchMessageException, JsonMappingException, JsonProcessingException {

		List<ServidorDTO> listaServidorDTO = new ArrayList<ServidorDTO>();
		
		AutenticacaoForm autenticacaoForm = new AutenticacaoForm();
		autenticacaoForm.setEmail(getUsuario());
		autenticacaoForm.setPassword(getSenha());
		
		HttpEntity requestEnty = new HttpEntity<>(autenticacaoForm);	
		
        String url = BASE_RH + getUrl() + pagina; 
        
		String response = restTemplate.exchange(url, HttpMethod.POST, requestEnty, String.class).getBody();

		ObjectMapper objectMapper = new ObjectMapper();
		DadosServidorDTO dadosServidorDTO = objectMapper.readValue(response, DadosServidorDTO.class);   	
		
//		DadosServidorDTO dadosServidorDTO = postForEntity(BASE_RH+getUrl() + pagina, autenticacaoForm, DadosServidorDTO.class);
		
        log.info("-- ReadRHService - ControlRead -------------------------------- PAGINA ------------------>" + pagina );
		listaServidorDTO = Arrays.asList(dadosServidorDTO.getData());
		
		for ( ServidorDTO servidorDTO   : listaServidorDTO) {	
			servidorDTO.setPagina(pagina);		
		}	
		
		return listaServidorDTO;
	}

	@Override
    @Recover
    public void recover(HttpServerErrorException e) {
        log.debug("##### -- ReadRHService --- RECOVER --- #####" );
    }
	
	
	@Override
	public 	List<LotacaoDTO> readCollectionLotacao(int pagina) {	
		
		RestTemplate restTemplate = new RestTemplateBuilder()
		        .additionalMessageConverters(new MappingJackson2HttpMessageConverter()) // For JSON conversion
		        .additionalMessageConverters(new StringHttpMessageConverter(StandardCharsets.UTF_8)) // For HTML conversion
		        .build();
		
		List<LotacaoDTO> listaLotacaoDTO = new ArrayList<LotacaoDTO>();	
		
		AutenticacaoForm autenticacaoForm = new AutenticacaoForm();
		autenticacaoForm.setEmail(getUsuario());
		autenticacaoForm.setPassword(getSenha());
		
		HttpEntity requestEnty = new HttpEntity<>(autenticacaoForm);	
		
        String url = BASE_RH+getUrlLotacao(); 
        
		ResponseEntity<DadosLotacaoDTO> response = restTemplate.exchange(
		        url,
		        HttpMethod.POST,
		        requestEnty,
		        DadosLotacaoDTO.class);        
		DadosLotacaoDTO dadosLotacaoDTO = response.getBody();	   	
		
//		DadosLotacaoDTO dadosLotacaoDTO =  postForEntity(BASE_RH+getUrlLotacao(), autenticacaoForm, DadosLotacaoDTO.class);	
		
		listaLotacaoDTO = Arrays.asList(dadosLotacaoDTO.getData());		

		return listaLotacaoDTO;
	}	
	
	

	public Logger getLog() {
		return log;
	}

	public void setLog(Logger log) {
		this.log = log;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getMetodo() {
		return metodo;
	}

	public void setMetodo(String metodo) {
		this.metodo = metodo;
	}

	public Integer getPaginaInicial() {
		return paginaInicial;
	}

	public void setPaginaInicial(Integer paginaInicial) {
		this.paginaInicial = paginaInicial;
	}

	public Integer getTotalPaginas() {
		return totalPaginas;
	}

	public void setTotalPaginas(Integer totalPaginas) {
		this.totalPaginas = totalPaginas;
	}


	public boolean isRetornoConfigurarLeitura() {
		return retornoConfigurarLeitura;
	}

	public void setRetornoConfigurarLeitura(boolean retornoConfigurarLeitura) {
		this.retornoConfigurarLeitura = retornoConfigurarLeitura;
	}

	public boolean isRetornoContinuarLeitura() {
		return retornoContinuarLeitura;
	}

	public void setRetornoContinuarLeitura(boolean retornoContinuarLeitura) {
		this.retornoContinuarLeitura = retornoContinuarLeitura;
	}

	public int getPagina() {
		return pagina;
	}

	public void setPagina(int pagina) {
		this.pagina = pagina;
	}

	public String getUrlLotacao() {
		return urlLotacao;
	}

	public void setUrlLotacao(String urlLotacao) {
		this.urlLotacao = urlLotacao;
	}


	public int getContadorPaginasDecider() {
		return contadorPaginasDecider;
	}

	public void setContadorPaginasDecider(int contadorPaginasDecider) {
		this.contadorPaginasDecider = contadorPaginasDecider;
	}


	public boolean isRetornoParadaDoJob() {
		return retornoParadaDoJob;
	}


	public void setRetornoParadaDoJob(boolean retornoParadaDoJob) {
		this.retornoParadaDoJob = retornoParadaDoJob;
	}	

}
