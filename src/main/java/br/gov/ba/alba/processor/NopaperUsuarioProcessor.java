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
	private static final String PASSWORD =  "!Alba1234";
	private static final String ID_CARD_ISSUER_SSP_BA = "SSP - Secretaria de Segurança Pública";
	
//  valores de produção	
//	private static final String STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac";
//	private static final String USER_ACCOUNT_TYPE_ID = "0beb4ed2-2251-4d48-84c0-4ddd99e7d5d1";
//	private static final String POSITION_ID_SEM_UNIDADE = "d4443866-5c66-4e07-ae26-1da1bb349b9e";
//	private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a";
	
//  valores de homologação	
	private static final String STATUS_ID = "b2336d97-abf4-4d6d-0fd2-08dc18cbea87";
	private static final String USER_ACCOUNT_TYPE_ID = "7bf52aff-c2d8-4b2f-4d11-08dc18cbec0d";
	private static final String POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97";
	private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19";
	
	
	public NopaperUsuarioDTO process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();

		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()).longValue());  
		
		if  (userAlbanet != null) {
			if	((userAlbanet.getLotacao().getCodigo() != null )  &&  (!userAlbanet.getLotacao().getCodigo().isEmpty())  &&  userAlbanet.getCodigoUnidade() != null    ) {
				Optional<Usuario> usuario = usuarioRepository.findByLogin(userAlbanet.getCodigo().toString());
				if (usuario.isPresent()) {
					nopaperUsuarioDTO = setarDadosUsuario(usuario.get() , userAlbanet);
				}
			}
		}		
		return nopaperUsuarioDTO;		
	}	
	

	public NopaperUsuarioDTO  setarDadosUsuario(Usuario usuario , UsuarioAlbanet userAlbanet ) throws HttpServerErrorException, SocketException, NoSuchMessageException {
		
		System.out.println("USUARIO = "+ userAlbanet.getCodigo());
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
		
		Items items = nopaperRestService.getUsuarioNopaper(usuario.getCodigo().toString(), userAlbanet.getCpf());	
	
		if (items != null) {
			nopaperUsuarioDTO.setId(items.getId());
		} 

		nopaperUsuarioDTO.setPassword(PASSWORD);
		nopaperUsuarioDTO.setExternalId(usuario.getCodigo().toString());
		nopaperUsuarioDTO.setUserName(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setRegistration(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
		nopaperUsuarioDTO.setName(userAlbanet.getNome()+"_TESTE3");
				
		if (userAlbanet.getEmail() == null ) {
			nopaperUsuarioDTO.setInstitutionalEmail(userAlbanet.getEmail());
			nopaperUsuarioDTO.setEmail(userAlbanet.getEmail());
		}else {
			nopaperUsuarioDTO.setInstitutionalEmail(userAlbanet.getEmail().toLowerCase());
			nopaperUsuarioDTO.setEmail(userAlbanet.getEmail().toLowerCase());
		}	
		
		nopaperUsuarioDTO.setUserStatusId(STATUS_ID);		
		
		nopaperUsuarioDTO.setStatus(STATUS_ENABLED);
//		if  (userAlbanet.getStatus().equals("D"))   { 
//			if (userAlbanet.getCodigo().toString().equals(nopaperUsuarioDTO.getUserName()) ) {
//				nopaperUsuarioDTO.setStatus(STATUS_DISABLED); 	
//				System.out.println("====================INATIVO MESMO CADASTRO=================>"+userAlbanet.getCodigo());
//			} 
//		}		
		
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
		
		PrimaryUserGroup nopaperPrimaryUserGroupDTO = setarnopaperPrimaryUserGroupDTO(userAlbanet);
//		nopaperUsuarioDTO.setPrimaryUserGroupId(nopaperPrimaryUserGroupDTO.getGroupId());
		nopaperUsuarioDTO.setPrimaryUserGroupId("d7d4c176-843e-45bd-0322-08dc18f271e5");
		nopaperUsuarioDTO.setPrimaryUserGroup(nopaperPrimaryUserGroupDTO);
		
		return nopaperUsuarioDTO;
	}
		
	
	public PrimaryUserGroup  setarnopaperPrimaryUserGroupDTO(UsuarioAlbanet userAlbanet) {
		PrimaryUserGroup nopaperPrimaryUserGroupDTO = new PrimaryUserGroup();
		
		nopaperPrimaryUserGroupDTO.setIsPrimary(true);
//		nopaperPrimaryUserGroupDTO.setResponsibleGroup(false);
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
//			nopaperPrimaryUserGroupDTO.setExternalId("CP");	
		} else {
			nopaperPrimaryUserGroupDTO.setGroupId(grupo.getIdNopaper());
//			nopaperPrimaryUserGroupDTO.setExternalId(grupo.getExternalId());	
		}
		nopaperPrimaryUserGroupDTO.setGroupId("d7d4c176-843e-45bd-0322-08dc18f271e5");		
//		nopaperPrimaryUserGroupDTO.setExternalId(null);	
		
		nopaperPrimaryUserGroupDTO.setStatus(STATUS_ENABLED);	
		return nopaperPrimaryUserGroupDTO;
	}


}
