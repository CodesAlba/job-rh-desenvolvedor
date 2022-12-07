package br.gov.ba.alba.processor;


import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;


public class NopaperUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> {
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	static final Long REDA_REG_ESP_DE_DIREITO_ADMINISTRAT  = 1024l;
	
	
	
	public NopaperUsuarioDTO process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
	
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
		
		if ( (userAlbanet != null)   &&   (userAlbanet.isSincronizacao()) ) {
			nopaperUsuarioDTO = setarDadosDoUsuario(userAlbanet, servidorSincronizacaoRh);
		}
		return nopaperUsuarioDTO;		
	}	

	
	public NopaperUsuarioDTO setarDadosDoUsuario(UsuarioAlbanet userAlbanet, ServidorSincronizacaoRh servidorSincronizacaoRh)  {
		NopaperUsuarioDTO nopaperUsuarioDTO = new NopaperUsuarioDTO();
		nopaperUsuarioDTO.setCpf(userAlbanet.getCpf());
		nopaperUsuarioDTO.setEmail(userAlbanet.getEmail());
		nopaperUsuarioDTO.setFoto(servidorSincronizacaoRh.getFoto());
		nopaperUsuarioDTO.setLotacao(servidorSincronizacaoRh.getLotacao());
		nopaperUsuarioDTO.setLotacao_id(servidorSincronizacaoRh.getLotacao_id().toString());			
		if (servidorSincronizacaoRh.getLotacao_id().equals(REDA_REG_ESP_DE_DIREITO_ADMINISTRAT) ) {
			nopaperUsuarioDTO.setLotacao(userAlbanet.getLotacao().getNome());
			nopaperUsuarioDTO.setLotacao_id(userAlbanet.getLotacao().getCodigo());		
		}		
		nopaperUsuarioDTO.setLotacao(userAlbanet.getLotacao().getNome());
		nopaperUsuarioDTO.setLotacao_id(userAlbanet.getLotacao().getCodigo());
		nopaperUsuarioDTO.setMatricula(userAlbanet.getCodigo().toString());
		nopaperUsuarioDTO.setNome(userAlbanet.getNome());
		nopaperUsuarioDTO.setStatus(userAlbanet.getStatus());
		nopaperUsuarioDTO.setUnidade(servidorSincronizacaoRh.getUnidade());
		nopaperUsuarioDTO.setUnidade_id(servidorSincronizacaoRh.getUnidade_id());	
		return nopaperUsuarioDTO;			
	}

}
