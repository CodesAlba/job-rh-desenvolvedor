package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperResquest;
import br.gov.ba.alba.dto.NopaperResquestPost;
import br.gov.ba.alba.dto.NopaperUserGroupDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.NopaperUsuarioInsertDTO;
import br.gov.ba.alba.dto.NopaperUsuarioUpdateDTO;
import br.gov.ba.alba.service.exception.MetodoInvalidoException;
import br.gov.ba.alba.service.exception.UrlInvalidaException;

@Service
public class NopaperRestService extends RestService<NopaperCargoDTO> implements ControlWrite {
	
	static final String BASE  = "https://service-nopaper-alba-rel.azurewebsites.net/public/v1";
	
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
    public void writeUsuarioNopaper(NopaperUsuarioDTO nopaperUsuarioDTO) {				

		if (nopaperUsuarioDTO.getId() != null) {
			NopaperUsuarioUpdateDTO nopaperUsuarioUpdateDTO = nopaperParserService.parserUsuarioUpdate(nopaperUsuarioDTO);
			System.out.println("===UPDATE=================>" + nopaperUsuarioUpdateDTO.getName()+ " QT = "+totalGeralUpdate);
//			ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
//			try {
//				String json = ow.writeValueAsString(nopaperUsuarioUpdateDTO);
//
//				System.out.println(json);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
			if (nopaperUsuarioDTO.getExternalId() != null) {
				postForEntity(BASE + "/users/import", nopaperUsuarioUpdateDTO, NopaperUsuarioUpdateDTO.class);
			}			
			
			NopaperUserGroupDTO nopaperUserGroupDTO = nopaperParserService.parserUsuarioGrupoUpdate(nopaperUsuarioUpdateDTO);
//			ObjectWriter ow1 = new ObjectMapper().writer().withDefaultPrettyPrinter();
//			try {
//				String json = ow1.writeValueAsString(nopaperUserGroupDTO);
//
//				System.out.println(json);
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}					
			postForEntity(BASE + "/user-groups/import", nopaperUserGroupDTO, NopaperUserGroupDTO.class);	
			totalGeralUpdate++;
		} 
//		else {
//				NopaperUsuarioInsertDTO nopaperUsuarioInsertDTO = nopaperParserService.parserUsuarioInsert(nopaperUsuarioDTO);
//				if (nopaperUsuarioDTO.getId() == null) {
//					System.out.println("===insert=================>" + nopaperUsuarioInsertDTO.getName()+ " QT = "+totalGeralInsert);
//					ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
//					try {
//						String json = ow.writeValueAsString(nopaperUsuarioInsertDTO);
//						System.out.println(json);
//					} catch (JsonProcessingException e) {
//						e.printStackTrace();
//					}
//					if (nopaperUsuarioDTO.getExternalId() != null) {
//						postForEntity(BASE + "/users/import", nopaperUsuarioInsertDTO, NopaperUsuarioInsertDTO.class);
//					}
//					
//					Items items = getUsuarioNopaper(nopaperUsuarioDTO.getExternalId(), nopaperUsuarioDTO.getDocument());	
//					nopaperUsuarioDTO.setId(items.getId());
//					nopaperUsuarioUpdateDTO = nopaperParserService.parserUsuarioUpdate(nopaperUsuarioDTO);	
//					NopaperUserGroupDTO nopaperUserGroupDTO = nopaperParserService.parserUsuarioGrupoUpdate(nopaperUsuarioUpdateDTO);
//					ObjectWriter ow1 = new ObjectMapper().writer().withDefaultPrettyPrinter();
//					try {
//						String json = ow1.writeValueAsString(nopaperUserGroupDTO);
//		
//						System.out.println(json);
//					} catch (JsonProcessingException e) {
//						e.printStackTrace();
//					}					
//					postForEntity(BASE + "/user-groups/import", nopaperUserGroupDTO, NopaperUserGroupDTO.class);	
//					
//					totalGeralInsert++;
//				}
//		}
	}		
	
	@Qualifier( value = "restTemplate")
    public void postCargoNopaper(NopaperCargoDTO nopaperCargoDTO) {	
		
		NopaperResquestPost nopaperResquestPost = nopaperParserService.nopaperParserCargo(nopaperCargoDTO);		
		
//		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
//		try {
//			String json = ow.writeValueAsString(nopaperResquestPost);
//			
//			System.out.println(json);
//		} catch (JsonProcessingException e) {
//			e.printStackTrace();
//		}	
				
		postForEntity(BASE+"/positions/import", nopaperResquestPost, NopaperResquestPost.class);
	}	

	@Qualifier( value = "restTemplate")
    public void postGrupoNopaper(NopaperGrupoDTO nopaperGrupoDTO) {
		
//		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
//		try {
//			String json = ow.writeValueAsString(nopaperGrupoDTO);
//			
//			System.out.println(json);
//		} catch (JsonProcessingException e) {
//			e.printStackTrace();
//		}
		
		postForEntity(BASE+"/groups/import", nopaperGrupoDTO, NopaperGrupoDTO.class);
	}	
	
	@Qualifier( value = "restTemplate")
    public List<Items> getCargoNopaper() {		
		NopaperResquest nopaperRequest = new NopaperResquest();				
		nopaperRequest =  getForEntity(BASE+"/positions", null, NopaperResquest.class);			
		return nopaperRequest.getValue().getItems();
	}
	
	
	@Qualifier( value = "restTemplate")
    public Items getUsuarioNopaper(String externalId, String cpf) {		
		NopaperResquest nopaperRequest = new NopaperResquest();	
		Items items = new Items();
		
		nopaperRequest =  getForEntity(BASE+"/users?Filter=externalId=="+externalId, null, NopaperResquest.class);
		
		if (nopaperRequest.getValue().getTotalItems().equals(0)) { 			
			nopaperRequest =  getForEntity(BASE+"/users?Filter=document=="+cpf, null, NopaperResquest.class);
		}	
		
		if (!nopaperRequest.getValue().getTotalItems().equals(0)) { 			
			items = nopaperRequest.getValue().getItems().get(0);
		}
				
		return items;
	}
	
	
	@Qualifier( value = "restTemplate")
    public List<Items> getGrupoNopaper(int totalPaginas) {	
		
		NopaperResquest nopaperRequest = new NopaperResquest();	
		
		List<Items> listaCompletaItems = new ArrayList<Items>();
		
		while (pagina <= totalPaginas )	{
			List<Items> listaItems = new ArrayList<Items>();
			nopaperRequest =  getForEntity(BASE+"/groups?Page="+pagina, null, NopaperResquest.class);	
			listaItems = nopaperRequest.getValue().getItems();
			listaCompletaItems.addAll(listaItems);
			pagina++;
		}	
		return listaCompletaItems;
	}
	
	
	@Qualifier( value = "restTemplate")
	public int calcularTotalPaginas() {
		NopaperResquest nopaperRequest = new NopaperResquest();				
		nopaperRequest =  getForEntity(BASE+"/groups", null, NopaperResquest.class);			
		int totalPaginas = (nopaperRequest.getValue().getTotalItems() / 50) + 1;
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
