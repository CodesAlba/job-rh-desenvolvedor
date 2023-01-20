package br.gov.ba.alba.processor;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.PrimaryUserGroup;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.GrupoNopaperRepository;
import br.gov.ba.alba.repository.UnidadeNopaperRepository;
import br.gov.ba.alba.repository.UsuarioRepository;
import br.gov.ba.alba.service.NopaperRestService;


public class NopaperUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> {
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	@Autowired
	private UnidadeNopaperRepository unidadeNopaperRepository; 

	@Autowired
	private GrupoNopaperRepository grupoNopaperRepository; 
	
	@Autowired
	private UsuarioRepository usuarioRepository;	
	
	@Autowired
	private NopaperRestService nopaperRestService;

	private static final boolean TRUE =  true;	
	private static final boolean FALSE =  false;	
	private static final String LEGAL_TYPE =  "Person";	
	private static final String STATUS_ENABLED =  "Enabled";	
	private static final String STATUS_DISABLED =  "Disabled";
	private static final String SERVIDOR =  "Servidor";
	private static final String ID_CARD =  "9999999999";
	private static final String PHONE_NUMBER =  "7199999999";
	private static final String PASSWORD =  "alba123";
//	private static final String STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac";
	private static final String STATUS_ID = "dc7ce01b-8084-4201-ba26-08dad13ec0ff";
	private static final String USER_ACCOUNT_TYPE_ID = "6d58a4f1-9b68-465b-95d8-c148d6706058" ;	
	
	
	public NopaperUsuarioDTO process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
	
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
		
		if ( (userAlbanet != null)  &&  (userAlbanet.getLotacao().getCodigo() != null )  &&  
		        	(!userAlbanet.getLotacao().getCodigo().isEmpty())  &&  userAlbanet.getCodigoUnidade() != null    ) {
				Optional<Usuario> usuario = usuarioRepository.findByLogin(userAlbanet.getCodigo().toString());
				if (usuario.isPresent()) {
					Items items = nopaperRestService.getUsuarioNopaper(usuario.get().getCodigo().toString());			
					System.out.println("====USER =====>"+items.getName()+ " == ID == "+ items.getId() + " == cadastro == "+ items.getUserName());
					nopaperUsuarioDTO = setarDadosUsuario(usuario.get() , userAlbanet, items);
				}
		}
		
		return nopaperUsuarioDTO;		
	}	

	


	public NopaperUsuarioDTO  setarDadosUsuario(Usuario usuario , UsuarioAlbanet userAlbanet, Items items ) {
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
		
		if (items.getId() != null) {
			nopaperUsuarioDTO.setId(items.getId());
		} else {
			nopaperUsuarioDTO.setPassword(PASSWORD);
		}		
		nopaperUsuarioDTO.setExternalId(usuario.getCodigo().toString());
		nopaperUsuarioDTO.setUserName(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setRegistration(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
		nopaperUsuarioDTO.setName(userAlbanet.getNome());
		nopaperUsuarioDTO.setEmail(userAlbanet.getEmail());
		nopaperUsuarioDTO.setInstitutionalEmail(userAlbanet.getEmail());
		nopaperUsuarioDTO.setUserStatusId(STATUS_ID);
		nopaperUsuarioDTO.setLegalType(LEGAL_TYPE);
		nopaperUsuarioDTO.setIdCard(ID_CARD);
		nopaperUsuarioDTO.setPhoneNumber(ID_CARD);
		nopaperUsuarioDTO.setPhoneNumber(PHONE_NUMBER);
		
		nopaperUsuarioDTO.setDate(LocalDateTime.now().toString());
		nopaperUsuarioDTO.setDateIdCard(LocalDateTime.now().toString());
		
		nopaperUsuarioDTO.setUserAccountTypeId(USER_ACCOUNT_TYPE_ID);
		nopaperUsuarioDTO.setUserAccountTypeName(SERVIDOR);
		nopaperUsuarioDTO.setStatus(STATUS_ENABLED);
		nopaperUsuarioDTO.setPreRegistration(false);
		nopaperUsuarioDTO.setIntegrateLinksManually(true);

		PrimaryUserGroup nopaperPrimaryUserGroupDTO = setarnopaperPrimaryUserGroupDTO(userAlbanet);
		nopaperUsuarioDTO.setPrimaryUserGroupId(nopaperPrimaryUserGroupDTO.getGroupId());
		nopaperUsuarioDTO.setPrimaryUserGroup(nopaperPrimaryUserGroupDTO);
		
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
			unidade.setIdNopaper("7d42e73e-53a2-4b10-bbfc-6e98d993ce52");
		}else {
			nopaperPrimaryUserGroupDTO.setPositionId(unidade.getIdNopaper());			
		}
		
		GrupoNopaper grupo = grupoNopaperRepository.findByExternalId(userAlbanet.getLotacao().getCodigo());
		if (grupo == null) {
			nopaperPrimaryUserGroupDTO.setGroupId("27f1fb88-7bdd-490f-b81c-01d9e6c17f2c");
			nopaperPrimaryUserGroupDTO.setExternalId("0120.A.");
			nopaperPrimaryUserGroupDTO.setStatus(STATUS_ENABLED);
		} else {
			nopaperPrimaryUserGroupDTO.setGroupId(grupo.getIdNopaper());
			nopaperPrimaryUserGroupDTO.setExternalId(grupo.getExternalId());
			nopaperPrimaryUserGroupDTO.setStatus(STATUS_ENABLED);			
		}
		
		return nopaperPrimaryUserGroupDTO;
	}


}
