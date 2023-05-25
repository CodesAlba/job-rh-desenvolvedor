package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.service.EmailService;
import br.gov.ba.alba.service.UsuarioAlbanetService;


public class AlbanetProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> {
	
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	@Autowired
	private UsuarioAlbanetService usuarioAlbanetService;
	
	@Autowired
	private EmailService senhaService;
	
	
	public UsuarioAlbanet process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
		
		if(userAlbanet == null) {
			UsuarioAlbanet userAlbanetNovo = new UsuarioAlbanet();
			userAlbanetNovo = usuarioAlbanetService.setarDadosDoUsuarioAlbanet(servidorSincronizacaoRh);
//			senhaService.enviarEmailUsuarioNovo(userAlbanetNovo);			
			userAlbanet = userAlbanetNovo;	        	
		}else if(userAlbanet.isSincronizacao()) {
			userAlbanet = usuarioAlbanetService.setarDadosDoUsuarioAlbanetUpdate(userAlbanet, servidorSincronizacaoRh);
		}

		return userAlbanet;
		
	}	
	


}
