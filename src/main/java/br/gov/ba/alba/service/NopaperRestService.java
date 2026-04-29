package br.gov.ba.alba.service;

import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.NoSuchMessageException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.ItemsCargo;
import br.gov.ba.alba.dto.ItemsGrupo;
import br.gov.ba.alba.dto.ItensUsuario;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperResponse;
import br.gov.ba.alba.dto.NopaperResquest;
import br.gov.ba.alba.dto.NopaperResquestCargo;
import br.gov.ba.alba.dto.NopaperResquestGrupo;
import br.gov.ba.alba.dto.NopaperResquestPost;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.NopaperUsuarioInsertDTO;
import br.gov.ba.alba.dto.ResponseItensUsuario;
import br.gov.ba.alba.service.exception.MetodoInvalidoException;
import br.gov.ba.alba.service.exception.UrlInvalidaException;



@Service
public class NopaperRestService  implements ControlWrite {
	
	@Autowired
	public HttpHeadersService httpHeadersService;
	
	@Autowired
	private UnidadeNopaperService unidadeNopaperService;
	
	@Autowired
	private GrupoNopaperService grupoNopaperService;
	
	@Value("${app.restservice.base.nopaper}")
	private String BASE_NOPAPER;
	
	public int totalGeralUpdate = 0;		
	public int totalGeralInsert = 0;
	
	@Autowired(required=true)
	private RestTemplate restTemplate;	
	
	private Logger log = LoggerFactory.getLogger(NopaperRestService.class);
	private String usuario;
	private String senha;	
	private String url;		
	private String metodo;	
	private int pagina;	 
	
	@Autowired
	private NopaperParserService nopaperParserService;
	

	@Override
	public boolean configurarGravacao(String usuario, String senha, String url, String metodo, String... parmetros) {
		
		boolean gravacaoOk = true;
			
		if (url.isEmpty()) {
			gravacaoOk = false;
			throw new UrlInvalidaException("URL gravação inválida");
		}		
			
		if (!metodo.contentEquals("POST")) {
			gravacaoOk = false;
			throw new MetodoInvalidoException("Método gravação inválido");
		}
		
		this.usuario = usuario;
		this.senha   = senha;
		this.url = url;
		this.metodo = metodo;

		return gravacaoOk;
	} 
	

	@Qualifier( value = "restTemplate")
    public NopaperResponse writeUsuarioNopaper(NopaperUsuarioDTO nopaperUsuarioDTO) throws HttpServerErrorException, SocketException {		
		
		if  (nopaperUsuarioDTO.isUsuarioDTOPreenchido()) {				
			if (nopaperUsuarioDTO.getId() != null) {   
	            log.info("##### ===UPDATE=========> #####  "+ nopaperUsuarioDTO.getName() + " - " + nopaperUsuarioDTO.getUserName() + " QT = " + totalGeralUpdate);
				NopaperResponse response = postUsuarioNopaper(nopaperUsuarioDTO);
				totalGeralUpdate++;
				return response;
			} else {
				log.info("##### ===INSERT=========> #####  "+ nopaperUsuarioDTO.getName() + " - " + nopaperUsuarioDTO.getUserName() + " QT = " + totalGeralInsert);
				NopaperResponse response = postUsuarioNopaper(nopaperUsuarioDTO);						
				totalGeralInsert++;
				return response;
			}
		}
		return null;
	}	
	
// PUT de USERS Desativado	
//	@Qualifier( value = "restTemplate")
//    @Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
//	public void postUpdateUsuario(NopaperUsuarioDTO nopaperUsuarioDTO)   throws HttpServerErrorException, SocketException, NoSuchMessageException {
//		NopaperUsuarioUpdateDTO nopaperUsuarioUpdateDTO  = new NopaperUsuarioUpdateDTO();
//		
//		nopaperUsuarioUpdateDTO = nopaperParserService.parserUsuarioUpdate(nopaperUsuarioDTO);	
//		
//        String url = BASE_NOPAPER + "/users/"+ nopaperUsuarioUpdateDTO.getId();       
//		
//		HttpEntity requestEnty = new HttpEntity<>(nopaperUsuarioUpdateDTO, httpHeadersService.retornaHeaders());
//		
//		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
//		try {	String json = ow.writeValueAsString(requestEnty);
//				System.out.println(json);
//		} catch (JsonProcessingException e) {
//				e.printStackTrace();  
//		}	        
//        restTemplate.put(url, requestEnty, NopaperUsuarioUpdateDTO.class);
//		log.info("##### ===NopaperResponse PUT ===> #####  " + requestEnty.hashCode() + " == " + requestEnty.getBody().toString());
//	}
	
	
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public NopaperResponse postUsuarioNopaper(NopaperUsuarioDTO nopaperUsuarioDTO) throws HttpServerErrorException, SocketException, NoSuchMessageException  {
		
		NopaperUsuarioInsertDTO nopaperUsuarioInsertDTO = nopaperParserService.parserUsuarioInsert(nopaperUsuarioDTO);
		
        String url = BASE_NOPAPER + "/users/import";        
		
		HttpEntity requestEnty = new HttpEntity<>(nopaperUsuarioInsertDTO, httpHeadersService.retornaHeaders());
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}

		try {
			ResponseEntity<NopaperResponse> responseEntity = restTemplate.postForEntity(url, requestEnty, NopaperResponse.class);
			log.info("##### ===NopaperResponse POST===> #####  " + responseEntity.getStatusCodeValue() + " == " + responseEntity.getBody().getData().toString());
			return responseEntity.getBody();
		} catch (HttpStatusCodeException e) {
			log.error("##### Erro POST Usuário Nopaper - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
			throw e;
		}
	}
	
	
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
    public NopaperResponse postCargoNopaper(NopaperCargoDTO nopaperCargoDTO) throws HttpServerErrorException, SocketException, NoSuchMessageException  {			
		
		NopaperResquestPost nopaperResquestPost = nopaperParserService.nopaperParserCargo(nopaperCargoDTO);	
		
		ItemsCargo itemCargo = nopaperParserService.nopaperParserItemsCargo(nopaperCargoDTO);	
		
		HttpEntity requestEnty = new HttpEntity<>(itemCargo, httpHeadersService.retornaHeaders());
		
		String url = BASE_NOPAPER + "/positions";  
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}

		try {
			ResponseEntity<NopaperResponse> responseEntity = restTemplate.postForEntity(url, requestEnty, NopaperResponse.class);
			
			if (responseEntity.getStatusCode().is2xxSuccessful()) {
				String idCargo = responseEntity.getBody().getData();                    
				UnidadeNopaper unidade = new UnidadeNopaper();						
				unidade.setIdNopaper(idCargo);
				unidade.setNomeNopaper(nopaperResquestPost.getItems().get(0).getName());
				unidade.setExternalId(nopaperCargoDTO.getExternalId());
				long longValue = Long.parseLong(nopaperCargoDTO.getExternalId());
				unidade.setCodigoUnidade(longValue);
				unidadeNopaperService.salvarUnidadeNopaper(unidade);       	
			}       
			return responseEntity.getBody();
		} catch (HttpStatusCodeException e) {
			log.error("##### Erro POST Cargo Nopaper - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
			throw e;
		}
	}	
	

	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
    public NopaperResponse postGrupoNopaper(NopaperGrupoDTO nopaperGrupoDTO) throws HttpServerErrorException, SocketException, NoSuchMessageException  {
		
		HttpEntity requestEnty = new HttpEntity<>(nopaperGrupoDTO, httpHeadersService.retornaHeaders());
		
		String url = BASE_NOPAPER + "/groups";  
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}

		try {
			ResponseEntity<NopaperResponse> responseEntity = restTemplate.postForEntity(url, requestEnty, NopaperResponse.class);
	 
			if (responseEntity.getStatusCode().is2xxSuccessful()) {
				String idGrupo = responseEntity.getBody().getData(); 
				GrupoNopaper grupoNopaper = new GrupoNopaper();            
				grupoNopaper.setCodigoGrupo(nopaperGrupoDTO.getExternalId());
				grupoNopaper.setExternalId(nopaperGrupoDTO.getExternalId());
				grupoNopaper.setIdNopaper(idGrupo);
				grupoNopaper.setNomeNopaper(nopaperGrupoDTO.getName());
				grupoNopaper.setTypeIdNopaper(nopaperGrupoDTO.getTypeId());
				grupoNopaperService.salvarGrupoNopaper(grupoNopaper);    	
			}         
			return responseEntity.getBody();
		} catch (HttpStatusCodeException e) {
			log.error("##### Erro POST Grupo Nopaper - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
			throw e;
		}
	}	
	
	
	@Qualifier( value = "restTemplate")
    public List<ItemsCargo> getCargoNopaper() {		
		NopaperResquestCargo nopaperRequestCargo = new NopaperResquestCargo();	
		
        String url = BASE_NOPAPER+"/positions";        
		
		HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}
	
		ResponseEntity<NopaperResquestCargo> response = restTemplate.exchange(
		        url,
		        HttpMethod.GET,
		        requestEnty,
		        NopaperResquestCargo.class);	
		
		nopaperRequestCargo = response.getBody();
			
		return nopaperRequestCargo.getData().getItems();
	}
		
		
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
    public Items getUsuarioNopaper(String externalId, String cpf) throws HttpServerErrorException, SocketException, NoSuchMessageException  {	
		
		NopaperResquest nopaperRequest = new NopaperResquest();	
		Items items = new Items();
			
        String urlCpf      = BASE_NOPAPER + "/users?Filter=document==" + cpf; 
        
		HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
		
		try {
			ResponseEntity<NopaperResquest> response = restTemplate.exchange(urlCpf, HttpMethod.GET, requestEnty, NopaperResquest.class);
			nopaperRequest = response.getBody();
		} catch (HttpClientErrorException.NotFound e) {
			log.warn("##### Usuário não encontrado no Nopaper (404) CPF: " + cpf);
			return items;
		} catch (HttpStatusCodeException e) {
			log.error("##### Erro ao buscar usuário no Nopaper - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
			throw e;
		} catch (Exception e) {
			log.error("##### Erro inesperado ao buscar usuário no Nopaper: " + e.getMessage());
			throw e;
		}

		if (nopaperRequest != null && nopaperRequest.getData() != null && nopaperRequest.getData().getTotalItems() != null && !nopaperRequest.getData().getTotalItems().equals(0)) { 
			items = nopaperRequest.getData().getItems().get(0);
		}		
		return items;
	}
		
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public Items getUsuarioNopaperPorCPF(String externalId, String cpf) throws HttpServerErrorException, SocketException, NoSuchMessageException  {	
			
			NopaperResquest nopaperRequest = new NopaperResquest();	
			Items items = new Items();
				
	        String urlCpf      = BASE_NOPAPER + "/users?Filter=document==" + cpf; 
	        
			HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
			
			try {
				ResponseEntity<NopaperResquest> response = restTemplate.exchange(urlCpf, HttpMethod.GET, requestEnty, NopaperResquest.class);
				nopaperRequest = response.getBody();
			} catch (HttpClientErrorException.NotFound e) {
				log.warn("##### Usuário não encontrado no Nopaper (404) CPF: " + cpf);
				return items;
			} catch (HttpStatusCodeException e) {
				log.error("##### Erro ao buscar usuário no Nopaper (Por CPF) - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
				throw e;
			} catch (Exception e) {
				log.error("##### Erro inesperado ao buscar usuário no Nopaper (Por CPF): " + e.getMessage());
				throw e;
			}

			if (nopaperRequest != null && nopaperRequest.getData() != null && nopaperRequest.getData().getTotalItems() != null && !nopaperRequest.getData().getTotalItems().equals(0)) { 
				items = nopaperRequest.getData().getItems().get(0);
			}		
			return items;
		}

	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public ItensUsuario getItensUsuarioNopaper(String cpf) throws HttpServerErrorException, SocketException, NoSuchMessageException  {	
			
			ResponseItensUsuario responseDto = new ResponseItensUsuario();
				
	        String urlCpf = BASE_NOPAPER + "/users?Filter=document==" + cpf; 
	        
			HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
			
			try {
				ResponseEntity<ResponseItensUsuario> response = restTemplate.exchange(urlCpf, HttpMethod.GET, requestEnty, ResponseItensUsuario.class);
				responseDto = response.getBody();
			} catch (HttpClientErrorException.NotFound e) {
				log.warn("##### Itens de usuário não encontrados no Nopaper (404) CPF: " + cpf);
				return null;
			} catch (HttpStatusCodeException e) {
				log.error("##### Erro ao buscar itens de usuário no Nopaper - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
				throw e;
			} catch (Exception e) {
				log.error("##### Erro inesperado ao buscar itens de usuário no Nopaper: " + e.getMessage());
				throw e;
			}

			if (responseDto != null && responseDto.getData() != null) { 
				return responseDto.getData();
			}		
			return null;
		}

	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public ItensUsuario getItensUsuarioNopaperById(String id) throws HttpServerErrorException, SocketException, NoSuchMessageException  {	
			
			ResponseItensUsuario responseDto = new ResponseItensUsuario();
				
	        String url = BASE_NOPAPER + "/users/" + id; 
	        
			HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
			
			try {
				ResponseEntity<ResponseItensUsuario> response = restTemplate.exchange(url, HttpMethod.GET, requestEnty, ResponseItensUsuario.class);
				responseDto = response.getBody();
			} catch (HttpClientErrorException.NotFound e) {
				log.warn("##### Usuário não encontrado por ID no Nopaper (404) ID: " + id);
				return null;
			} catch (HttpStatusCodeException e) {
				log.error("##### Erro ao buscar usuário por ID no Nopaper - Código: " + e.getRawStatusCode() + " - Mensagem: " + e.getResponseBodyAsString());
				throw e;
			} catch (Exception e) {
				log.error("##### Erro inesperado ao buscar usuário por ID no Nopaper: " + e.getMessage());
				throw e;
			}

			if (responseDto != null && responseDto.getData() != null) { 
				return responseDto.getData();
			}		
			return null;
		}
	
	
	@Qualifier( value = "restTemplate")
    public List<ItemsGrupo> getGrupoNopaper(int totalPaginas)  {	
		
		NopaperResquestGrupo nopaperResquestGrupo = new NopaperResquestGrupo();	
		
		List<ItemsGrupo> listaCompletaItems = new ArrayList<ItemsGrupo>();
		
		while (pagina <= totalPaginas )	{
			List<ItemsGrupo> listaItems = new ArrayList<ItemsGrupo>();
			
			RestTemplate restTemplate = new RestTemplate();
			
	        String url = BASE_NOPAPER + "/groups?Page="+pagina; 
			
			HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
			
			ResponseEntity<NopaperResquestGrupo> response = restTemplate.exchange(url, HttpMethod.GET, requestEnty, NopaperResquestGrupo.class);			
			nopaperResquestGrupo = response.getBody();
			
			listaItems = nopaperResquestGrupo.getData().getItems();
			listaCompletaItems.addAll(listaItems);
			pagina++;
		}	
		return listaCompletaItems;
	}
	
	
	@Qualifier( value = "restTemplate")
	public int calcularTotalPaginas() {
		NopaperResquestGrupo nopaperResquestGrupo = new NopaperResquestGrupo();		
		
        String url = BASE_NOPAPER + "/groups"; 
		
		HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
		
		ResponseEntity<NopaperResquestGrupo> response = restTemplate.exchange(url, HttpMethod.GET, requestEnty, NopaperResquestGrupo.class);			
		nopaperResquestGrupo = response.getBody();
		
		int totalPaginas = (nopaperResquestGrupo.getData().getTotalItems() / 50) + 1;
		this.pagina = 1;		
		return totalPaginas;
	}
	

	public RestTemplate getRestTemplate() {
		return restTemplate;
	}

	public void setRestTemplate(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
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

	public int getPagina() {
		return pagina;
	}

	public void setPagina(int pagina) {
		this.pagina = pagina;
	}

}
