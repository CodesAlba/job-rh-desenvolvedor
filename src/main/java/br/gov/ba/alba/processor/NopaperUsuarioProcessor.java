package br.gov.ba.alba.processor;


import java.net.SocketException;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.NoSuchMessageException;
import org.springframework.web.client.HttpServerErrorException;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.ItensUsuario;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.PrimaryUserGroup;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.GrupoNopaperRepository;
import br.gov.ba.alba.repository.UnidadeNopaperRepository;
import br.gov.ba.alba.repository.UsuarioRepository;
import br.gov.ba.alba.service.NopaperParserService;
import br.gov.ba.alba.service.NopaperRestService;
import br.gov.ba.alba.service.UsuarioAlbanetService;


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
	
	@Autowired
	private UsuarioAlbanetService usuarioAlbanetService;

	@Autowired
	private NopaperParserService nopaperParserService;

	private static final String LEGAL_TYPE =  "Person";	
	private static final String STATUS_ENABLED =  "Enabled";	
	private static final String STATUS_DISABLE =  "Disabled";	
	private static final String SERVIDOR =  "Servidor";
	private static final String ID_CARD =  "9999999999";
	private static final String PHONE_NUMBER =  "7199999999";
	private static final String PASSWORD =  "!Alba1234";
	private static final String ID_CARD_ISSUER_SSP_BA = "SSP - Secretaria de Segurança Pública";
	private static final String ORIGIN_INTERNAL = "Internal";
	
//  valores de produção	
	private static final String STATUS_ID_ATIVO    = "633e55cc-1622-4acc-3ba7-08dc33cddb39";
	private static final String STATUS_ID_DEMITIDO = "9b51c94e-eaa5-4865-3baa-08dc33cddb39";
	private static final String USER_ACCOUNT_TYPE_ID = "edc1d75e-d514-40e5-6616-08dc33cddbd8";
	private static final String POSITION_ID_SEM_UNIDADE = "1554c798-da8c-4265-9c9a-08dc33d01fc3";
	private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a";
	
//  valores de homologação	
//	private static final String STATUS_ID_ATIVO = "b579cca7-3356-4d76-5632-08dc2d77a827";
//	private static final String STATUS_ID_DEMITIDO = "84d109f0-1674-4fca-5635-08dc2d77a827";
//	private static final String USER_ACCOUNT_TYPE_ID = "31a6d225-ed21-4c46-bc90-08dc2d77a8d8";
//	private static final String POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97";
//	private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19";
//	
	
	public NopaperUsuarioDTO process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()).longValue());  
		
		if  (userAlbanet != null) {
			if	((userAlbanet.getLotacao().getCodigo() != null )  &&  (!userAlbanet.getLotacao().getCodigo().isEmpty())  &&  userAlbanet.getCodigoUnidade() != null    ) {
				Optional<Usuario> usuario = usuarioRepository.findByLogin(userAlbanet.getCodigo().toString());
				if (usuario.isPresent()) {
					return setarDadosUsuario(usuario.get() , userAlbanet);
				}
			}
		}		
		return null;		
	}	
	

	public NopaperUsuarioDTO  setarDadosUsuario(Usuario usuario , UsuarioAlbanet userAlbanet ) throws HttpServerErrorException, SocketException, NoSuchMessageException {
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();		
		
		Items items = nopaperRestService.getUsuarioNopaperPorCPF(usuario.getCodigo().toString(), userAlbanet.getCpf());	

		// Desativação
		if ( userAlbanet.getStatus().equals("D") ) {	
			if (items != null && items.getId() != null) {
			   ItensUsuario itensUsuario = nopaperRestService.getItensUsuarioNopaperById(items.getId());	
			   if (itensUsuario != null && itensUsuario.getUserName().contentEquals(usuario.getLogin())) {
					nopaperUsuarioDTO = setarUsuarioNopaper(items, usuario, userAlbanet);
					nopaperUsuarioDTO.setId(items.getId());	
					nopaperUsuarioDTO.setStatus(STATUS_DISABLE);	
					nopaperUsuarioDTO.setUserStatusId(STATUS_ID_DEMITIDO);	
					System.out.print("========= Usuario D Desativado =========> " + nopaperUsuarioDTO.getDocument() + " == " + nopaperUsuarioDTO.getUserName() );
			   }
			}			
		}

		// Ativação  
		if ( userAlbanet.getStatus().equals("A") ) {
			nopaperUsuarioDTO = setarUsuarioNopaper(items, usuario, userAlbanet);
			if (items != null && items.getId() != null) {
			   nopaperUsuarioDTO.setId(items.getId());
			}
			nopaperUsuarioDTO.setStatus(STATUS_ENABLED);		
			nopaperUsuarioDTO.setUserStatusId(STATUS_ID_ATIVO);
			System.out.print("========= Usuario A =========> " + nopaperUsuarioDTO.getDocument() + " == " + nopaperUsuarioDTO.getUserName() );
		}
		return nopaperUsuarioDTO;
	}
	
		
	public NopaperUsuarioDTO  setarUsuarioNopaper(Items items, Usuario usuario, UsuarioAlbanet userAlbanet) {
	
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();	
		nopaperUsuarioDTO.setPassword(PASSWORD);
		nopaperUsuarioDTO.setExternalId(usuario.getCodigo().toString());
		nopaperUsuarioDTO.setUserName(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setRegistration(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
		nopaperUsuarioDTO.setName(userAlbanet.getNome());		
		
		if (userAlbanet.getEmail() == null ) {
			nopaperUsuarioDTO.setInstitutionalEmail(usuarioAlbanetService.gerarEmail().toLowerCase());
			nopaperUsuarioDTO.setEmail(usuarioAlbanetService.gerarEmail().toLowerCase());
		} else {
			nopaperUsuarioDTO.setInstitutionalEmail(userAlbanet.getEmail().toLowerCase());
			nopaperUsuarioDTO.setEmail(userAlbanet.getEmail().toLowerCase());		
		}
		
		nopaperUsuarioDTO.setLegalType(LEGAL_TYPE);
		nopaperUsuarioDTO.setIdCard(ID_CARD);
		nopaperUsuarioDTO.setPhoneNumber(ID_CARD);
		nopaperUsuarioDTO.setPhoneNumber(PHONE_NUMBER);
	
		nopaperUsuarioDTO.setDate(LocalDateTime.now().minusYears(21).toString());
		nopaperUsuarioDTO.setDateIdCard(LocalDateTime.now().minusDays(1).toString());
		
		nopaperUsuarioDTO.setUserAccountTypeId(USER_ACCOUNT_TYPE_ID);
		nopaperUsuarioDTO.setUserAccountTypeName(SERVIDOR);

		nopaperUsuarioDTO.setPreRegistration(false);
		nopaperUsuarioDTO.setIntegrateLinksManually(false);
		nopaperUsuarioDTO.setIdCardIssuer(ID_CARD_ISSUER_SSP_BA);
		
		nopaperUsuarioDTO.setOrigin(ORIGIN_INTERNAL);
		
		PrimaryUserGroup nopaperPrimaryUserGroupDTO = setarnopaperPrimaryUserGroupDTO(userAlbanet);
		nopaperUsuarioDTO.setPrimaryUserGroupId(null);
		nopaperUsuarioDTO.setPrimaryUserGroup(nopaperPrimaryUserGroupDTO);		
		
		return nopaperUsuarioDTO;
	}
	
	
	public PrimaryUserGroup  setarnopaperPrimaryUserGroupDTO(UsuarioAlbanet userAlbanet) {
		PrimaryUserGroup nopaperPrimaryUserGroupDTO = new PrimaryUserGroup();
		
		nopaperPrimaryUserGroupDTO.setIsPrimary(true);
		nopaperPrimaryUserGroupDTO.setMainResponsibleGroup(false);
		
		UnidadeNopaper unidade = unidadeNopaperRepository.findByExternalId(userAlbanet.getCodigoUnidade().toString());
		if (unidade == null) {
			unidade = new UnidadeNopaper();
			unidade.setIdNopaper(POSITION_ID_SEM_UNIDADE);	
		}
		nopaperPrimaryUserGroupDTO.setPositionId(unidade.getIdNopaper());	
		
		GrupoNopaper grupo = grupoNopaperRepository.findByExternalId(userAlbanet.getLotacao().getCodigo());
		if (grupo == null) {
			nopaperPrimaryUserGroupDTO.setGroupId(GROUP_ID_NAO_LOTACAO_IDENTIFICADA);			
		} else {
			nopaperPrimaryUserGroupDTO.setGroupId(grupo.getIdNopaper());
		}
		
		nopaperPrimaryUserGroupDTO.setStatus(STATUS_ENABLED);	
		return nopaperPrimaryUserGroupDTO;
	}


}
