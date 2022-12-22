package br.gov.ba.alba.processor;


import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.PrimaryUserGroup;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.GrupoNopaperRepository;
import br.gov.ba.alba.repository.UnidadeNopaperRepository;
import br.gov.ba.alba.repository.UsuarioRepository;
import br.gov.ba.alba.service.WriteNopaperService;


public class NopaperUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> {
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	@Autowired
	private WriteNopaperService writeNopaperService;
	
	@Autowired
	private UnidadeNopaperRepository unidadeNopaperRepository; 

	@Autowired
	private GrupoNopaperRepository grupoNopaperRepository; 
	
	@Autowired
	private UsuarioRepository usuarioRepository;	

	private static final String STATUS_ENABLED =  "Enabled";	
	private static final String STATUS_DISABLED =  "Disabled";
	private static final String SERVIDOR =  "Servidor";
	private static final String PASSWORD =  "teste123";
	private static final String STATUS_ID = "dc7ce01b-8084-4201-ba26-08dad13ec0ff";
	
	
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
		nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
		nopaperUsuarioDTO.setName(userAlbanet.getNome());		
		nopaperUsuarioDTO.setEmail(userAlbanet.getEmail());
		nopaperUsuarioDTO.setUserStatusId(STATUS_ID);
		nopaperUsuarioDTO.setPassword(PASSWORD);
		nopaperUsuarioDTO.setUserAccountTypeId(SERVIDOR);
		nopaperUsuarioDTO.setPreRegistration(false);
		nopaperUsuarioDTO.setIntegrateLinksManually(true);		
		if (userAlbanet.getStatus().equals("A")) {
			nopaperUsuarioDTO.setStatus(STATUS_ENABLED);
		}else {
			nopaperUsuarioDTO.setStatus(STATUS_DISABLED);
		}			
		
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
		
		UnidadeNopaper unidade = unidadeNopaperRepository.findByExternalId(userAlbanet.getCodigoUnidade().toString());		
		primaryUserGroup.setPositionId(unidade.getIdNopaper());
		primaryUserGroup.setExternalId(unidade.getExternalId());
		
		GrupoNopaper grupo = grupoNopaperRepository.findByExternalId(userAlbanet.getLotacao().getCodigo());
		primaryUserGroup.setGroupId(grupo.getIdNopaper());
		
		return primaryUserGroup;
	}

}
