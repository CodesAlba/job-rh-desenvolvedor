package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperResquest;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.service.exception.MetodoInvalidoException;
import br.gov.ba.alba.service.exception.UrlInvalidaException;

@Service
public class WriteNopaperService extends RestService<NopaperCargoDTO> implements ControlWrite {
	
	@Autowired
	private NopaperParserService nopaperParserService;
	
	@Autowired(required=true)
	private RestTemplate restTemplate;	
	private Logger log = LoggerFactory.getLogger(WriteNopaperService.class);
	private String usuario;
	private String senha;	
	private String url;		
	private String metodo;	
	private int pagina;	
	

	@Override
	public boolean configurarGravacao(String usuario, String senha, String url, String metodo, String... parmetros) {
		
		boolean gravacaoOk = true;
		
//		if ( usuario.isEmpty() || senha.isEmpty() ) {
//			gravacaoOk = false;
//			throw new AutenticacaoInvalidaException("Usuario/Senha gravação da autenticação inválido");		
//		}
			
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
		postForEntity("users/import", nopaperUsuarioDTO, NopaperUsuarioDTO.class);	
	}		
	
	@Qualifier( value = "restTemplate")
    public void postCargoNopaper(NopaperCargoDTO nopaperCargoDTO) {	
		postForEntity("/positions/import", nopaperCargoDTO, NopaperCargoDTO.class);
	}	

	@Qualifier( value = "restTemplate")
    public void postGrupoNopaper(NopaperGrupoDTO nopaperGrupoDTO) {
		postForEntity("/groups/import", nopaperGrupoDTO, NopaperGrupoDTO.class);
	}	
	
	@Qualifier( value = "restTemplate")
    public List<Items> getCargoNopaper() {		
		NopaperResquest nopaperRequest = new NopaperResquest();				
		nopaperRequest =  getForEntity("/positions", null, NopaperResquest.class);			
		return nopaperRequest.getValue().getItems();
	}
	
	@Qualifier( value = "restTemplate")
    public List<Items> getGrupoNopaper(int totalPaginas) {	
		
		NopaperResquest nopaperRequest = new NopaperResquest();	
		
		List<Items> listaCompletaItems = new ArrayList<Items>();
		
		while (pagina <= totalPaginas )	{
			List<Items> listaItems = new ArrayList<Items>();
			nopaperRequest =  getForEntity("/groups?Page="+pagina, null, NopaperResquest.class);	
			listaItems = nopaperRequest.getValue().getItems();
			listaCompletaItems.addAll(listaItems);
			pagina++;
		}	
		return listaCompletaItems;
	}
	
	@Qualifier( value = "restTemplate")
	public int calcularTotalPaginas() {
		NopaperResquest nopaperRequest = new NopaperResquest();				
		nopaperRequest =  getForEntity("/groups", null, NopaperResquest.class);			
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
