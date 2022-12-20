package br.gov.ba.alba.processor;


import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.PrimaryUserGroup;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.UsuarioRepository;


public class NopaperUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> {
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	@Autowired
	private UsuarioRepository usuarioRepository;	
	static final String LEGAL_TYPE_PERSON  = "Person";	
	private static final String STATUS_ENABLED =  "Enabled";
	
	private static final String STATUS_DISABLED =  "Disabled";
	private static final String EMAIL_INSTITUCIONAL =  "dirinfo@alba.ba.gov.br";
	
	
	public NopaperUsuarioDTO process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
	
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
		
		if (userAlbanet != null)   {
			nopaperUsuarioDTO = setarDadosDoUsuario(userAlbanet, servidorSincronizacaoRh);
		}
		return nopaperUsuarioDTO;		
	}	

	
	public NopaperUsuarioDTO setarDadosDoUsuario(UsuarioAlbanet userAlbanet, ServidorSincronizacaoRh servidorSincronizacaoRh)  {
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();		
		PrimaryUserGroup primaryUserGroup = new PrimaryUserGroup();
		
		Optional<Usuario> usuario = usuarioRepository.findByLogin(userAlbanet.getCodigo().toString());
		
		nopaperUsuarioDTO.setExternalId(usuario.get().getCodigo().toString());
		nopaperUsuarioDTO.setUserName(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setLegalType(LEGAL_TYPE_PERSON);
		nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
		nopaperUsuarioDTO.setName(userAlbanet.getNome());
		nopaperUsuarioDTO.setStatus(STATUS_ENABLED);
		nopaperUsuarioDTO.setInstitutionalEmail(userAlbanet.getEmail());
		nopaperUsuarioDTO.setPreRegistration(true);
		nopaperUsuarioDTO.setIntegrateLinksManually(true);
		
		primaryUserGroup = setarDadosDoGrupo(userAlbanet);
		
		return nopaperUsuarioDTO;			
	}
	
	
	public 	PrimaryUserGroup	setarDadosDoGrupo(UsuarioAlbanet userAlbanet) {
		
		PrimaryUserGroup primaryUserGroup = new PrimaryUserGroup();
		
		primaryUserGroup.setPrimary(true);
		primaryUserGroup.setResponsibleGroup(false);
		primaryUserGroup.setMainResponsibleGroup(false);
		
		if (userAlbanet.getStatus().equals("A")) {
			primaryUserGroup.setStatus(STATUS_ENABLED);
		}else {
			primaryUserGroup.setStatus(STATUS_DISABLED);
		}
		
		primaryUserGroup.setExternalId(userAlbanet.getLotacao().getCodigo());
		
		return primaryUserGroup;
	}

}
