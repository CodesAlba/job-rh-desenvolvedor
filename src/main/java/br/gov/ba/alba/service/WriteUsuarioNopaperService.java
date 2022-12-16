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
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.TesteResquest;
import br.gov.ba.alba.dto.TipoCargoDTO;
import br.gov.ba.alba.form.AutenticacaoForm;
import br.gov.ba.alba.service.exception.MetodoInvalidoException;
import br.gov.ba.alba.service.exception.UrlInvalidaException;

@Service
public class WriteUsuarioNopaperService extends RestService<NopaperCargoDTO> implements ControlWrite {
	
	@Autowired(required=true)
	private RestTemplate restTemplate;	
	private Logger log = LoggerFactory.getLogger(WriteUsuarioNopaperService.class);
	private String usuario;
	private String senha;	
	private String url;		
	private String metodo;		
	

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

		AutenticacaoForm autenticacaoForm = new AutenticacaoForm();
		autenticacaoForm.setEmail(getUsuario());
		autenticacaoForm.setPassword(getSenha());
		
//		NopaperUsuarioDTO usuarioNopeperDTO = postForEntity(getUrl() , autenticacaoForm, NopaperUsuarioDTO.class);	
	}
	
	
	@Qualifier( value = "restTemplate")
    public void writeCargoNopaper(NopaperCargoDTO nopaperCargoDTO) {
		
		TesteResquest testeRequest = new TesteResquest();
		List<Items> items = new ArrayList<>();
		
		Items item = new Items();
		
		item.setDescription(nopaperCargoDTO.getDescription());
		item.setExternalId(nopaperCargoDTO.getExternalId());
		item.setName(nopaperCargoDTO.getName());
		item.setOrder(nopaperCargoDTO.getOrder());
		item.setTypeId(nopaperCargoDTO.getTypeId());
		item.setTypeName(nopaperCargoDTO.getTypeName());
		items.add(item);
		testeRequest.setItems(items);
		NopaperCargoDTO cargoDTO = postForEntity("/positions/import", testeRequest, NopaperCargoDTO.class);
		
		System.out.println("Resposta "+cargoDTO.getName());
		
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

}
