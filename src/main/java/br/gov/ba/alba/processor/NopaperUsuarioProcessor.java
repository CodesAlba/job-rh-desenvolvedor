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


public class NopaperUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> {
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	@Autowired
	private UnidadeNopaperRepository unidadeNopaperRepository; 

	@Autowired
	private GrupoNopaperRepository grupoNopaperRepository; 
	
	@Autowired
	private UsuarioRepository usuarioRepository;	

	private static final boolean TRUE =  true;	
	private static final boolean FALSE =  false;	
	private static final String STATUS_ENABLED =  "Enabled";	
	private static final String STATUS_DISABLED =  "Disabled";
	private static final String SERVIDOR =  "Servidor";
	private static final String PASSWORD =  "alba123";
	private static final String STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac";
	private static final String USER_ACCOUNT_TYPE_ID = "0beb4ed2-2251-4d48-84c0-4ddd99e7d5d1";	
	
	
	public NopaperUsuarioDTO process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
	
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
		
		if ( (userAlbanet != null)  && 
		        (userAlbanet.getLotacao().getCodigo() != null )  &&  
		        	(!userAlbanet.getLotacao().getCodigo().isEmpty())  &&  	
		        		userAlbanet.getCodigoUnidade() != null    ) {
					nopaperUsuarioDTO = setarDadosDoUsuario(userAlbanet, servidorSincronizacaoRh);
		}
		
		return nopaperUsuarioDTO;		
	}	

	
	public NopaperUsuarioDTO setarDadosDoUsuario(UsuarioAlbanet userAlbanet, ServidorSincronizacaoRh servidorSincronizacaoRh)  {
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();		
		
		Optional<Usuario> usuario = usuarioRepository.findByLogin(userAlbanet.getCodigo().toString());
		
		if (usuario.isPresent()) {
					nopaperUsuarioDTO.setExternalId(usuario.get().getCodigo().toString());
					nopaperUsuarioDTO.setUserName(userAlbanet.getCodigo().toString());
					nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
					nopaperUsuarioDTO.setName(userAlbanet.getNome());
					nopaperUsuarioDTO.setEmail(userAlbanet.getEmail());
					nopaperUsuarioDTO.setUserStatusId(STATUS_ID);
					nopaperUsuarioDTO.setPassword(PASSWORD);
					nopaperUsuarioDTO.setUserAccountTypeId(USER_ACCOUNT_TYPE_ID);
					nopaperUsuarioDTO.setUserAccountTypeName(SERVIDOR);
					nopaperUsuarioDTO.setStatus(STATUS_ENABLED);		
					nopaperUsuarioDTO.setPreRegistration(false);
					nopaperUsuarioDTO.setIntegrateLinksManually(true);
					
					PrimaryUserGroup nopaperPrimaryUserGroupDTO = new PrimaryUserGroup();
					nopaperPrimaryUserGroupDTO = setarnopaperPrimaryUserGroupDTO(userAlbanet);
					nopaperUsuarioDTO.setPrimaryUserGroup(nopaperPrimaryUserGroupDTO);
					System.out.println("====EXTERNAL_ID====>" + nopaperUsuarioDTO.getExternalId() + " USER_NAME  " + nopaperUsuarioDTO.getUserName() + " LOTACAO = " + userAlbanet.getLotacao().getCodigo());
		}
		
		return nopaperUsuarioDTO;
	}
	
	
	public PrimaryUserGroup  setarnopaperPrimaryUserGroupDTO(UsuarioAlbanet userAlbanet) {
		PrimaryUserGroup nopaperPrimaryUserGroupDTO = new PrimaryUserGroup();
		
		nopaperPrimaryUserGroupDTO.setIsPrimary(true);
		nopaperPrimaryUserGroupDTO.setResponsibleGroup(false);
		nopaperPrimaryUserGroupDTO.setMainResponsibleGroup(false);
		
		UnidadeNopaper unidade = unidadeNopaperRepository.findByExternalId(userAlbanet.getCodigoUnidade().toString());
		if (unidade == null) {
			unidade = new UnidadeNopaper();
			unidade.setIdNopaper("e72b98d5-f748-42fd-abd6-6f93fd9433cd");
		}
		nopaperPrimaryUserGroupDTO.setPositionId(unidade.getIdNopaper());
		
		GrupoNopaper grupo = grupoNopaperRepository.findByExternalId(userAlbanet.getLotacao().getCodigo());
		nopaperPrimaryUserGroupDTO.setGroupId(grupo.getIdNopaper());
		nopaperPrimaryUserGroupDTO.setExternalId(grupo.getExternalId());
		nopaperPrimaryUserGroupDTO.setStatus(STATUS_ENABLED);
		
		return nopaperPrimaryUserGroupDTO;
	}


}
