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
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.ItemsCargo;
import br.gov.ba.alba.dto.ItemsGrupo;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperResquest;
import br.gov.ba.alba.dto.NopaperResquestCargo;
import br.gov.ba.alba.dto.NopaperResquestGrupo;
import br.gov.ba.alba.dto.NopaperResquestPost;
import br.gov.ba.alba.dto.NopaperUserGroupDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.NopaperUsuarioInsertDTO;
import br.gov.ba.alba.dto.NopaperUsuarioUpdateDTO;
import br.gov.ba.alba.service.exception.MetodoInvalidoException;
import br.gov.ba.alba.service.exception.UrlInvalidaException;



@Service
public class NopaperRestService  implements ControlWrite {
	
	@Autowired
	public HttpHeadersService httpHeadersService;
	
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
    public void writeUsuarioNopaper(NopaperUsuarioDTO nopaperUsuarioDTO) throws HttpServerErrorException, SocketException {		
		
		if  (nopaperUsuarioDTO.isUsuarioDTOPreenchido()) {				
			if (nopaperUsuarioDTO.getId() != null) {   
				System.out.println("===UPDATE=================>" + nopaperUsuarioDTO.getName() + " - " + nopaperUsuarioDTO.getUserName() + " QT = " + totalGeralUpdate);
				postUpdateUsuario(nopaperUsuarioDTO);
				totalGeralUpdate++;
			} else {
				System.out.println("===INSERT=================>" + nopaperUsuarioDTO.getName()+ " = " + nopaperUsuarioDTO.getUserName()+ " QT = "+totalGeralInsert);
				postInsertUsuario(nopaperUsuarioDTO);						
				totalGeralInsert++;
			}
		}
	}	
   

	
	
	@Qualifier( value = "restTemplate")
    @Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public void postUpdateUsuario(NopaperUsuarioDTO nopaperUsuarioDTO)   throws HttpServerErrorException, SocketException, NoSuchMessageException {
		NopaperUsuarioUpdateDTO nopaperUsuarioUpdateDTO  = new NopaperUsuarioUpdateDTO();
		
		nopaperUsuarioUpdateDTO = nopaperParserService.parserUsuarioUpdate(nopaperUsuarioDTO);	
		
		RestTemplate restTemplate = new RestTemplate();
		
        String url = BASE_NOPAPER + "/users/import";        
		
		HttpEntity requestEnty = new HttpEntity<>(nopaperUsuarioUpdateDTO, httpHeadersService.retornaHeaders());
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}		
        restTemplate.postForEntity(url, requestEnty, NopaperUsuarioUpdateDTO.class);		
//		postForEntity(BASE_NOPAPER + "/users/import", nopaperUsuarioUpdateDTO, NopaperUsuarioUpdateDTO.class);
	}
	
	
	
	
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
	public void postInsertUsuario(NopaperUsuarioDTO nopaperUsuarioDTO) throws HttpServerErrorException, SocketException, NoSuchMessageException  {
		NopaperUsuarioUpdateDTO nopaperUsuarioUpdateDTO  = new NopaperUsuarioUpdateDTO();
		
		NopaperUsuarioInsertDTO nopaperUsuarioInsertDTO = nopaperParserService.parserUsuarioInsert(nopaperUsuarioDTO);

		RestTemplate restTemplate = new RestTemplate();
		
        String url = BASE_NOPAPER + "/users/import";        
		
		HttpEntity requestEnty = new HttpEntity<>(nopaperUsuarioInsertDTO, httpHeadersService.retornaHeaders());
	
        restTemplate.postForEntity(url, requestEnty, NopaperUsuarioInsertDTO.class);		
//		postForEntity(BASE_NOPAPER + "/users/import", nopaperUsuarioInsertDTO, NopaperUsuarioInsertDTO.class);
			
		Items items = getUsuarioNopaper(nopaperUsuarioDTO.getExternalId(), nopaperUsuarioDTO.getDocument());	
		nopaperUsuarioDTO.setId(items.getId());
		nopaperUsuarioUpdateDTO = nopaperParserService.parserUsuarioUpdate(nopaperUsuarioDTO);	
		NopaperUserGroupDTO nopaperUserGroupDTO = nopaperParserService.parserUsuarioGrupoUpdate(nopaperUsuarioUpdateDTO);
		
		requestEnty = new HttpEntity<>(nopaperUserGroupDTO, httpHeadersService.retornaHeaders());
		
		url = BASE_NOPAPER + "/user-groups/import";  
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}		
        restTemplate.postForEntity(url, requestEnty, NopaperUserGroupDTO.class);	
//		postForEntity(BASE_NOPAPER + "/user-groups/import", nopaperUserGroupDTO, NopaperUserGroupDTO.class);		
	}
	
	
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
    public void postCargoNopaper(NopaperCargoDTO nopaperCargoDTO) throws HttpServerErrorException, SocketException, NoSuchMessageException  {			
		
		NopaperResquestPost nopaperResquestPost = nopaperParserService.nopaperParserCargo(nopaperCargoDTO);	
		
		HttpEntity requestEnty = new HttpEntity<>(nopaperResquestPost, httpHeadersService.retornaHeaders());
		
		String url = BASE_NOPAPER + "/positions/import";  
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}		
        restTemplate.postForEntity(url, requestEnty, NopaperResquestPost.class);		
//		postForEntity(BASE_NOPAPER + "/positions/import", nopaperResquestPost, NopaperResquestPost.class);
	}	
	

	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
    public void postGrupoNopaper(NopaperGrupoDTO nopaperGrupoDTO) throws HttpServerErrorException, SocketException, NoSuchMessageException  {
//		
//		ObjectWriter ow1 = new ObjectMapper().writer().withDefaultPrettyPrinter();
//		try {
//			String json = ow1.writeValueAsString(nopaperGrupoDTO);
//			System.out.println(json);
//		} catch (JsonProcessingException e) {
//				e.printStackTrace();
//		}					
//		
		HttpEntity requestEnty = new HttpEntity<>(nopaperGrupoDTO, httpHeadersService.retornaHeaders());
		
		String url = BASE_NOPAPER + "/groups/import";  
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}		
        restTemplate.postForEntity(url, requestEnty, NopaperGrupoDTO.class);        
//		postForEntity(BASE_NOPAPER + "/groups/import", nopaperGrupoDTO, NopaperGrupoDTO.class);
	}	
	
	@Qualifier( value = "restTemplate")
    public List<ItemsCargo> getCargoNopaper() {		
		NopaperResquestCargo nopaperRequestCargo = new NopaperResquestCargo();	
		
		RestTemplate restTemplate = new RestTemplate();
		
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
	
//		nopaperRequest =  getForEntity(BASE_NOPAPER+"/positions", null, NopaperResquestCargo.class);			
		return nopaperRequestCargo.getValue().getItems();
	}
		
	@Qualifier( value = "restTemplate")
	@Retryable( value = {HttpServerErrorException.class, SocketException.class, ResourceAccessException.class }, maxAttempts = 5000, backoff = @Backoff(delay = 800000))
    public Items getUsuarioNopaper(String externalId, String cpf) throws HttpServerErrorException, SocketException, NoSuchMessageException  {		
		NopaperResquest nopaperRequest = new NopaperResquest();	
		Items items = new Items();
		
		RestTemplate restTemplate = new RestTemplate();
		
        String urlCadastro = BASE_NOPAPER + "/users?Filter=externalId==" + externalId; 
        String urlCpf = BASE_NOPAPER + "/users?Filter=document==" + cpf; 
		
		HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());
		
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
		try {
				String json = ow.writeValueAsString(requestEnty);
				System.out.println(json);
		} catch (JsonProcessingException e) {
				e.printStackTrace();  
		}		
		
		ResponseEntity<NopaperResquest> response = restTemplate.exchange(urlCadastro, HttpMethod.GET, requestEnty, NopaperResquest.class);			
		nopaperRequest = response.getBody();	
//		nopaperRequest =  getForEntity(urlCadastro, null, NopaperResquest.class);
		
		if (nopaperRequest.getValue().getTotalItems().equals(0)) {
			response = restTemplate.exchange(urlCpf, HttpMethod.GET, requestEnty, NopaperResquest.class);			
			nopaperRequest = response.getBody();
//			nopaperRequest =  getForEntity(BASE_NOPAPER + "/users?Filter=document==" + cpf, null, NopaperResquest.class);
		}			
		if (!nopaperRequest.getValue().getTotalItems().equals(0)) { 			
			items = nopaperRequest.getValue().getItems().get(0);
		}		
		return items;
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
			
//			nopaperResquestGrupo =  getForEntity(BASE_NOPAPER + "/groups?Page="+pagina, null, NopaperResquestGrupo.class);	
			
			listaItems = nopaperResquestGrupo.getValue().getItems();
			listaCompletaItems.addAll(listaItems);
			pagina++;
		}	
		return listaCompletaItems;
	}
	
	
	@Qualifier( value = "restTemplate")
	public int calcularTotalPaginas() {
		NopaperResquestGrupo nopaperResquestGrupo = new NopaperResquestGrupo();		
		
		RestTemplate restTemplate = new RestTemplate();
		
        String url = BASE_NOPAPER + "/groups"; 
		
		HttpEntity requestEnty = new HttpEntity<>(httpHeadersService.retornaHeaders());	
		
		ResponseEntity<NopaperResquestGrupo> response = restTemplate.exchange(url, HttpMethod.GET, requestEnty, NopaperResquestGrupo.class);			
		nopaperResquestGrupo = response.getBody();
		
//		nopaperResquestGrupo =  getForEntity(BASE_NOPAPER + "/groups", null, NopaperResquestGrupo.class);	
		
		int totalPaginas = (nopaperResquestGrupo.getValue().getTotalItems() / 50) + 1;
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
